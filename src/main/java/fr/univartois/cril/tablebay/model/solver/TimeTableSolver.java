package fr.univartois.cril.tablebay.model.solver;

import org.chocosolver.solver.Model;
import org.chocosolver.solver.Solver;
import fr.univartois.cril.tablebay.model.course.CoursePart;
import fr.univartois.cril.tablebay.model.group.StudentGroup;
import fr.univartois.cril.tablebay.model.teacher.Teacher;
import fr.univartois.cril.tablebay.model.room.Room;
import java.util.*;

public class TimeTableSolver {
    private final List<CoursePart> courses;
    private final List<Teacher> teachers;
    private final List<Room> rooms;
    private final int maxSlotsPerWeek;
    public static final int MAX_SLOT_PER_DAY = 21;
    private final List<Integer> blockedSlots;

    private Model model;
    private List<ScheduledCoursePart> allScheduledParts;
    private Map<CoursePart, List<ScheduledCoursePart>> coursePartsMap;
    private Map<StudentGroup, List<ScheduledCoursePart>> groupMap;

    // Constraint handlers
    private ScheduledCoursePartFactory scheduledPartFactory;
    private TeacherConstraintHandler teacherHandler;
    private RoomConstraintHandler roomHandler;
    private CourseConstraintHandler courseHandler;
    private GroupConstraintHandler groupHandler;
    private TimetableDisplayer timetableDisplayer;
    
    /**
     * Constructs a TimeTableSolver with the specified courses, teachers, rooms, and maximum slots per week
     * @param courses List of course parts to be scheduled
     * @param teachers List of available teachers
     * @param rooms List of available rooms
     * @param maxSlotsPerWeek Maximum number of time slots available per week
     */
    public TimeTableSolver(List<CoursePart> courses, List<Teacher> teachers, List<Room> rooms, int maxSlotsPerWeek, List<Integer> blockedSlots) {
        this.courses = courses;
        this.teachers = teachers;
        this.rooms = rooms;
        this.maxSlotsPerWeek = maxSlotsPerWeek;
        this.blockedSlots = blockedSlots;
    }
    
    /**
     * Initiates the solving process:
     * 1. Initializes the model
     * 2. Creates ScheduledCoursePart
     * 3. Adds all constraint for Room, Teacher, Course and Group
     * 4. Solves the model and displays results
     */
    public void solve() {
        initializeModel();
        createScheduledCourseParts();
        buildGroupMap(); // Important: Build the group map BEFORE applying constraints
        applyAllConstraints();
        solveAndDisplayResults();
    }
    
    /**
     * Initializes the constraint solver model and data structures.
     */
    private void initializeModel() {
        model = new Model("Timetable");
        allScheduledParts = new ArrayList<>();
        coursePartsMap = new HashMap<>();
        groupMap = new HashMap<>();
        
        // Initialize handlers
        scheduledPartFactory = new ScheduledCoursePartFactory(model, rooms, maxSlotsPerWeek, MAX_SLOT_PER_DAY, blockedSlots);
        teacherHandler = new TeacherConstraintHandler(model, teachers);
        roomHandler = new RoomConstraintHandler(model);
        courseHandler = new CourseConstraintHandler(model);
        groupHandler = new GroupConstraintHandler(model);
        timetableDisplayer = new TimetableDisplayer(rooms, MAX_SLOT_PER_DAY);
    }

    /**
     * Creates scheduled course parts considering teacher and course availability
     * For each course part, it generates the necessary scheduled sessions with
     * appropriate domain constraints on start times and room assignments
     */
    private void createScheduledCourseParts() {
        for (CoursePart cp : courses) {
            List<ScheduledCoursePart> sessions = scheduledPartFactory.createScheduledCourseParts(cp);
            coursePartsMap.put(cp, sessions);
            allScheduledParts.addAll(sessions);
        }
    }
    
    /**
     * Builds a mapping of student groups to their scheduled sessions.
     * This must be done before applying constraints to ensure all groups have
     * their sessions properly tracked for non-overlap constraints.
     */
    private void buildGroupMap() {
        groupMap.clear();
        
        // First, initialize the map with all groups
        initializeAllGroups();
        
        // Then map direct course assignments
        mapDirectCourseAssignments();
        
        // Finally, propagate sessions up and down the hierarchy
        propagateSessionsThroughHierarchy();
    }

    /**
     * Initialize all groups in the scheduling problem
     */
    private void initializeAllGroups() {
        // Add all explicitly mentioned groups
        for (CoursePart cp : courses) {
            if (cp.getGroups() != null) {
                for (StudentGroup group : cp.getGroups()) {
                    addGroupAndAllDescendants(group);
                }
            }
        }
    }
    
    /**
     * Add a group and all its descendants to the group map
     */
    private void addGroupAndAllDescendants(StudentGroup group) {
        if (!groupMap.containsKey(group)) {
            groupMap.put(group, new ArrayList<>());
        }
        
        // Add all child groups recursively
        if (group.getChildGroups() != null) {
            for (StudentGroup child : group.getChildGroups()) {
                addGroupAndAllDescendants(child);
            }
        }
    }
    
    /**
     * Map direct course assignments to groups
     */
    private void mapDirectCourseAssignments() {
        for (CoursePart cp : courses) {
            List<ScheduledCoursePart> sessions = coursePartsMap.get(cp);
            
            if (sessions != null && cp.getGroups() != null) {
                for (ScheduledCoursePart session : sessions) {
                    // Add this session to all groups it's directly assigned to
                    for (StudentGroup group : session.getGroups()) {
                        List<ScheduledCoursePart> groupSessions = groupMap.get(group);
                        if (groupSessions != null && !groupSessions.contains(session)) {
                            groupSessions.add(session);
                        }
                    }
                }
            }
        }
    }
    
    /**
     * Propagate sessions through the group hierarchy in both directions
     * - Parent groups share their sessions with child groups
     * - Child groups bubble up their sessions to parent groups
     */
    private void propagateSessionsThroughHierarchy() {
        boolean changed;
        do {
            changed = false;
            
            // Pass 1: Propagate down from parents to children
            changed |= propagateSessionsDownward();
            
            // Pass 2: Propagate up from children to parents
            changed |= propagateSessionsUpward();
            
        } while (changed);
    }
    
    /**
     * Propagate sessions from parent groups down to their children
     * @return true if any changes were made
     */
    private boolean propagateSessionsDownward() {
        boolean changed = false;
        
        for (StudentGroup parentGroup : groupMap.keySet()) {
            if (parentGroup.getChildGroups() != null && !parentGroup.getChildGroups().isEmpty()) {
                List<ScheduledCoursePart> parentSessions = groupMap.get(parentGroup);
                
                for (StudentGroup childGroup : parentGroup.getChildGroups()) {
                    List<ScheduledCoursePart> childSessions = groupMap.get(childGroup);
                    if (childSessions != null) {
                        for (ScheduledCoursePart session : parentSessions) {
                            if (!childSessions.contains(session)) {
                                childSessions.add(session);
                                changed = true;
                            }
                        }
                    }
                }
            }
        }
        
        return changed;
    }
    
    /**
     * Propagate sessions from child groups up to their parents
     * This ensures that parent groups are aware of all sessions involving their children
     * @return true if any changes were made
     */
    private boolean propagateSessionsUpward() {
        boolean changed = false;
        
        for (StudentGroup group : groupMap.keySet()) {
            StudentGroup parentGroup = group.getParentGroup();
            if (parentGroup != null && groupMap.containsKey(parentGroup)) {
                List<ScheduledCoursePart> childSessions = groupMap.get(group);
                List<ScheduledCoursePart> parentSessions = groupMap.get(parentGroup);
                
                for (ScheduledCoursePart session : childSessions) {
                    if (!parentSessions.contains(session)) {
                        parentSessions.add(session);
                        changed = true;
                    }
                }
            }
        }
        
        return changed;
    }

    private void applyAllConstraints() {
        // Course constraints
        courseHandler.addNonOverlapConstraints(courses, coursePartsMap);
        courseHandler.addCoursePartOrderConstraints(courses, coursePartsMap);
        
        // Teacher constraints
        teacherHandler.sessionNoOverlap(courses, coursePartsMap);
        teacherHandler.limitTeachingDaysPerWeek(courses, coursePartsMap);
        teacherHandler.limitGapsPerDay(courses, coursePartsMap);

        // Room constraints
        roomHandler.roomsNoOverlap(allScheduledParts);

        // Group constraints - using the built groupMap
        groupHandler.addGroupHierarchyConstraints(courses, coursePartsMap, groupMap);
        groupHandler.addGroupNonOverlapConstraints(courses, coursePartsMap, groupMap);
    }
    
    /**
     * Solves and displays the resulting timetables
     * If a solution is found, displays timetables for teachers, rooms, and groups
     * Else it just displays UNSAT
     */
    private void solveAndDisplayResults() {
        Solver solver = model.getSolver();
        if (solver.solve()) {
            System.out.println("Sat!");
            
            
            timetableDisplayer.displayTeachersTimetables(teachers, courses, coursePartsMap);
            timetableDisplayer.displayRoomsTimetables(allScheduledParts);
            timetableDisplayer.displayGroupsTimetables(groupMap);
        } else {
            System.out.println("UNSAT!");
        }
    }

    public Map<CoursePart, List<ScheduledCoursePart>> getCoursePartsMap() {
        return coursePartsMap;
    }
    /**
     * Returns all scheduled course parts generated by the solver
     *
     * @return A list of all scheduled course parts
     */
    public List<ScheduledCoursePart> getAllScheduledParts() {
        return allScheduledParts;
    }
    
    /**
     * Returns the map linking groups to their scheduled sessions
     * 
     * @return A map with student groups as keys and their scheduled sessions as values
     */
    public Map<StudentGroup, List<ScheduledCoursePart>> getGroupMap() {
        return groupMap;
    }
}