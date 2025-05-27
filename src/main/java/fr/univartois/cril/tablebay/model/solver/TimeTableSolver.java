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
        buildGroupMap();
        applyAllConstraints();
        solveAndDisplayResults();
    }
    
    /**
     * Initializes the model and data structures.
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
     * Builds a mapping of student groups to their scheduled sessions
     */
    private void buildGroupMap() {
        groupMap.clear();
        
        initializeAllGroups();
        mapDirectCourseAssignments();
        propagateSessions();
    }

    /**
     * Initialize all groups in the scheduling problem
     */
    private void initializeAllGroups() {
        // Add all explicitly mentioned groups
        for (CoursePart cp : courses) {
            if (cp.getGroups() != null) {
                for (StudentGroup group : cp.getGroups()) {
                    addGroupAndChilds(group);
                }
            }
        }
    }
    
    /**
     * Add a group and all its descendants to the group map
     */
    private void addGroupAndChilds(StudentGroup group) {
        if (!groupMap.containsKey(group)) {
            groupMap.put(group, new ArrayList<>());
        }
        
        // Add all child groups recursively
        if (group.getChildGroups() != null) {
            for (StudentGroup child : group.getChildGroups()) {
                addGroupAndChilds(child);
            }
        }
    }
    
    /**
     * Map direct course assignments to groups
     */
    private void mapDirectCourseAssignments() {
        for (CoursePart cp : courses) {
            List<ScheduledCoursePart> sessions = coursePartsMap.get(cp);
            
            if (shouldProcessCoursePart(cp, sessions)) {
                mapSessionsToGroups(sessions);
            }
        }
    }

    /**
     * Check if a course part should be processed for group mapping
     */
    private boolean shouldProcessCoursePart(CoursePart cp, List<ScheduledCoursePart> sessions) {
        return sessions != null && cp.getGroups() != null;
    }

    /**
     * Map sessions to their assigned groups
     */
    private void mapSessionsToGroups(List<ScheduledCoursePart> sessions) {
        for (ScheduledCoursePart session : sessions) {
            addSessionToAssignedGroups(session);
        }
    }

    /**
     * Add a session to all groups it's directly assigned to
     */
    private void addSessionToAssignedGroups(ScheduledCoursePart session) {
        for (StudentGroup group : session.getGroups()) {
            addSessionToGroup(session, group);
        }
    }

    /**
     * Add a session to a specific group if not already present
     */
    private void addSessionToGroup(ScheduledCoursePart session, StudentGroup group) {
        List<ScheduledCoursePart> groupSessions = groupMap.get(group);
        if (groupSessions != null && !groupSessions.contains(session)) {
            groupSessions.add(session);
        }
    }
    
    /**
     * Propagate sessions through the group hierarchy
     * Parent groups share their sessions with child groups
     */
    private void propagateSessions() {
        boolean changed;
        do {
            changed = false;
            
            changed |= propagateSessionsDownward();
        } while (changed);
    }
    
    /**
     * Propagate sessions from parent groups down to their children
     * @return true if any changes were made
     */
    private boolean propagateSessionsDownward() {
        boolean changed = false;
        
        for (StudentGroup parentGroup : groupMap.keySet()) {
            if (hasChildGroups(parentGroup)) {
                changed |= propagateParentSessionsToChildren(parentGroup);
            }
        }
        
        return changed;
    }

    /**
     * Check if a parent group has child groups
     */
    private boolean hasChildGroups(StudentGroup parentGroup) {
        return parentGroup.getChildGroups() != null && !parentGroup.getChildGroups().isEmpty();
    }

    /**
     * Propagate sessions from a parent group to all its children
     */
    private boolean propagateParentSessionsToChildren(StudentGroup parentGroup) {
        boolean changed = false;
        List<ScheduledCoursePart> parentSessions = groupMap.get(parentGroup);
        
        for (StudentGroup childGroup : parentGroup.getChildGroups()) {
            changed |= addParentSessionsToChild(childGroup, parentSessions);
        }
        
        return changed;
    }

    /**
     * Add parent sessions to a child group if they don't already exist
     */
    private boolean addParentSessionsToChild(StudentGroup childGroup, List<ScheduledCoursePart> parentSessions) {
        List<ScheduledCoursePart> childSessions = groupMap.get(childGroup);
        
        if (childSessions == null) {
            return false;
        }
        
        return addMissingSessions(childSessions, parentSessions);
    }

    /**
     * Add sessions that are missing from the target list
     */
    private boolean addMissingSessions(List<ScheduledCoursePart> targetSessions, List<ScheduledCoursePart> sourceSessions) {
        boolean changed = false;
        
        for (ScheduledCoursePart session : sourceSessions) {
            if (!targetSessions.contains(session)) {
                targetSessions.add(session);
                changed = true;
            }
        }
        
        return changed;
    }

    private void applyAllConstraints() {
        // Course constraints
        courseHandler.addNonOverlapConstraints(courses, coursePartsMap);
        courseHandler.addCoursePartOrderConstraints(courses, coursePartsMap);
        courseHandler.addParallelCourseConstraints(courses,coursePartsMap);
        // Teacher constraints
        teacherHandler.sessionNoOverlap(courses, coursePartsMap);
        teacherHandler.limitTeachingDaysPerWeek(courses, coursePartsMap);
        teacherHandler.limitGapsPerDay(courses, coursePartsMap);

        // Room constraints
        roomHandler.roomsNoOverlap(allScheduledParts);

        // Group constraints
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