package common.utility;

import common.components.StudyGroup;

import java.util.Comparator;

public class GroupComparator implements Comparator<StudyGroup> {
    public int compare(StudyGroup o1, StudyGroup o2) {
        return o1.getValue() - o2.getValue();
    }
}
