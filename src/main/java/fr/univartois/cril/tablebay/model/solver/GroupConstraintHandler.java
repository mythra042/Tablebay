package fr.univartois.cril.tablebay.model.solver;

import org.chocosolver.solver.Model;
import org.chocosolver.solver.variables.IntVar;
import fr.univartois.cril.tablebay.model.course.CoursePart;
import fr.univartois.cril.tablebay.model.course.CourseType;
import fr.univartois.cril.tablebay.model.group.GroupType;
import fr.univartois.cril.tablebay.model.group.StudentGroup;

import java.util.*;

public class GroupConstraintHandler {
    private final Model model;
    

    public GroupConstraintHandler(Model model) {
        this.model = model;
    }
    
    /**
     * Adds constraints to ensure that group hierarchies are respected:
     * - All PRACTICAL groups of a TUTORIAL must attend the TUTORIAL sessions together
     * - All TUTORIAL groups of a LECTURE must attend the LECTURE sessions together
     * 
     * @param courses List of course parts to schedule
     * @param coursePartsMap Map of course parts to their scheduled sessions
     * @param groupMap Map linking groups to their scheduled parts
     */
    public void addGroupHierarchyConstraints(List<CoursePart> courses, Map<CoursePart, List<ScheduledCoursePart>> coursePartsMap, Map<StudentGroup, List<ScheduledCoursePart>> groupMap) {
        for (CoursePart coursePart : courses) {
            List<ScheduledCoursePart> sessions = coursePartsMap.get(coursePart);
            if (coursePart.getGroups() == null || coursePart.getGroups().isEmpty() || sessions == null || sessions.isEmpty()) {
                continue;
            }
            
            // Group synchronization based on course type
            if (coursePart.getType() == CourseType.LECTURE) {
                // For lectures, all TUTORIAL groups and their PRACTICAL subgroups must attend together
                synchronizeGroupSessions(coursePart, sessions, GroupType.TUTORIAL);
            } else if (coursePart.getType() == CourseType.TUTORIAL) {
                // For tutorials, all PRACTICAL groups of the same TUTORIAL must attend together
                synchronizeGroupSessions(coursePart, sessions, GroupType.PRACTICAL);
            }
        }
    }
    
    /**
     * Synchronizes sessions for groups of the specified type that belong to this course part
     * 
     * @param coursePart The course part
     * @param sessions The scheduled sessions
     * @param groupType The type of groups to synchronize
     */
    private void synchronizeGroupSessions(CoursePart coursePart, List<ScheduledCoursePart> sessions, GroupType groupType) {
        List<StudentGroup> relevantGroups = new ArrayList<>();
        
        for (StudentGroup group : coursePart.getGroups()) {
            if (group.getType() == groupType) {
                relevantGroups.add(group);
            }
            
            // If looking for tutorial groups and this is a lecture, add child groups 
            if (groupType == GroupType.TUTORIAL && group.getType() == GroupType.LECTURE) {
                relevantGroups.addAll(group.getChildGroups());
            }
            
            // If looking for practical groups and this is a tutorial, add child groups
            if (groupType == GroupType.PRACTICAL && group.getType() == GroupType.TUTORIAL) {
                relevantGroups.addAll(group.getChildGroups());
            }
        }
        
        // If we have relevant groups, enforce that they attend the same sessions
        if (!relevantGroups.isEmpty() && relevantGroups.size() > 1) {
            enforceSameScheduleForGroups(sessions, relevantGroups);
        }
    }
    
    /**
     * Enforces that all groups attend the same sessions
     * 
     * @param sessions The scheduled sessions for a course part
     * @param groups The groups that must attend together
     */
    private void enforceSameScheduleForGroups(List<ScheduledCoursePart> sessions, List<StudentGroup> groups) {
        // For each session, ensure all groups have the same values for room and start time
        for (int i = 0; i < sessions.size(); i++) {
            ScheduledCoursePart firstSession = sessions.get(i);
            IntVar referenceStartTime = firstSession.getStartTime();
            IntVar referenceRoom = firstSession.getRoomIndex();
            
            // For multi-group sessions, reference and add constraints for each group
            for (StudentGroup group : groups) {
                for (ScheduledCoursePart session : sessions) {
                    if (session.getGroups().contains(group)) {
                        // Ensure this session has the same start time and room as the reference
                        model.arithm(session.getStartTime(), "=", referenceStartTime).post();
                        model.arithm(session.getRoomIndex(), "=", referenceRoom).post();
                    }
                }
            }
        }
    }
    
    /**
     * Adds constraints to ensure that a student group doesn't have overlapping sessions
     * 
     * @param courses List of course parts to schedule
     * @param coursePartsMap Map of course parts to their scheduled sessions
     * @param groupMap Map linking groups to their scheduled parts
     */
    public void addGroupNonOverlapConstraints(List<CoursePart> courses, 
                                            Map<CoursePart, List<ScheduledCoursePart>> coursePartsMap,
                                            Map<StudentGroup, List<ScheduledCoursePart>> groupMap) {
        // For each group, ensure no overlap in their schedule
        for (Map.Entry<StudentGroup, List<ScheduledCoursePart>> entry : groupMap.entrySet()) {
            StudentGroup group = entry.getKey();
            List<ScheduledCoursePart> groupSessions = entry.getValue();
            
            // Skip if no or only one session
            if (groupSessions == null || groupSessions.size() <= 1) {
                continue;
            }
            
            // Apply non-overlap constraints for sessions involving this group
            enforceNonOverlapForGroup(group, groupSessions);
        }
    }
    
    /**
     * Enforces that sessions for a group don't overlap
     * 
     * @param group The student group
     * @param sessions All sessions involving this group
     */
    private void enforceNonOverlapForGroup(StudentGroup group, List<ScheduledCoursePart> sessions) {
        int n = sessions.size();
        
        for (int i = 0; i < n; i++) {
            ScheduledCoursePart session1 = sessions.get(i);
            CoursePart cp1 = session1.getCoursePart();
            IntVar start1 = session1.getStartTime();
            int duration1 = cp1.getSlotDuration();
            
            for (int j = i + 1; j < n; j++) {
                ScheduledCoursePart session2 = sessions.get(j);
                CoursePart cp2 = session2.getCoursePart();
                IntVar start2 = session2.getStartTime();
                int duration2 = cp2.getSlotDuration();
                
                model.or(
                    model.arithm(start1, "<=", start2, "-", duration1),
                    model.arithm(start2, "<=", start1, "-", duration2)
                ).post();
            }
        }
    }
}