package server.utility;


import common.components.StudyGroup;
import common.exceptions.NotOriginalPassIdException;
import common.exceptions.ThereIsNoIdException;
import common.utility.User;
import server.DAO.StudyGroupDAO;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.stream.Collectors;

/**
 * Класс управляющий коллекциями.
 *
 * @author DmitryNiz
 */
public class CollectionManager {
    private final Set<String> passportIds = new HashSet<>();
    private final ReadWriteLock rwLock = new ReentrantReadWriteLock();
    private Set<StudyGroup> collection;


    public CollectionManager() {
        setCollection(StudyGroupDAO.loadCollection());
    }

    /**
     * @return коллекцию.
     */
    public Set<StudyGroup> getCollection() {
        rwLock.readLock().lock();
        try {
            return collection;
        } finally {
            rwLock.readLock().unlock();
        }
    }

    public void setCollection(Set<StudyGroup> collection) {
        rwLock.writeLock().lock();
        try {
            this.collection = collection;
            for (StudyGroup studyGroup : collection) {
                if (studyGroup.getGroupAdmin() != null) {
                    passportIds.add(studyGroup.getGroupAdmin().getPassportID());
                }
            }
        } finally {
            rwLock.writeLock().unlock();
        }
    }

    public void removeLower(StudyGroup studyGroup, StudyGroupDAO sdao, User user) throws SQLException {
        rwLock.writeLock().lock();
        try {
            java.util.Iterator<StudyGroup> iterator = collection.iterator();
            while (iterator.hasNext()) {
                StudyGroup group = iterator.next();

                if (group.getValue() < studyGroup.getValue()) {
                    int res = sdao.deleteGroupInDB(group.getId(), user);
                    if (res != -1) {
                        iterator.remove();
                        if (group.getGroupAdmin() != null) {
                            passportIds.remove(group.getGroupAdmin().getPassportID());
                        }
                    }
                }
            }
        } finally {
            rwLock.writeLock().unlock();
        }
    }

    public List<Integer> getSortedCollection() {
        rwLock.readLock().lock();
        try {
            return new ArrayList<>(collection)
                    .stream()
                    .map(StudyGroup::getStudentsCount)
                    .sorted()
                    .collect(Collectors.toList());
        } finally {
            rwLock.readLock().unlock();
        }
    }

    public void remove(StudyGroup studyGroup) {
        rwLock.writeLock().lock();
        try {
            collection.remove(studyGroup);
        } finally {
            rwLock.writeLock().unlock();
        }
    }

    public List<StudyGroup> getSortedByAdminCollection() {
        rwLock.readLock().lock();
        try {
            return new ArrayList<>(collection)
                    .stream()
                    .filter(s -> s.getGroupAdmin() != null)
                    .sorted(Comparator.comparing(s -> s.getGroupAdmin().getValue()))
                    .collect(Collectors.toList());
        } finally {
            rwLock.readLock().unlock();
        }
    }

    public StudyGroup getGroupByMinAdmin() {
        rwLock.readLock().lock();
        try {
            return collection.stream()
                    .filter(s -> s.getGroupAdmin() != null)
                    .min(Comparator.comparing(studyGroup -> studyGroup.getGroupAdmin().getValue()))
                    .orElse(null);
        } finally {
            rwLock.readLock().unlock();
        }
    }

    public void clear(List<Integer> list) throws SQLException {
        rwLock.writeLock().lock();
        try {
            for (Integer id : list) {
                collection.remove(getElementById(id));
            }
        } finally {
            rwLock.writeLock().unlock();
        }
    }

    public Set<String> getPassportIds() {
        rwLock.readLock().lock();
        try {
            return passportIds;
        } finally {
            rwLock.readLock().unlock();
        }
    }

    public void add(StudyGroup element) throws NotOriginalPassIdException {
        rwLock.writeLock().lock();
        try {
            if (element.getGroupAdmin() != null) {
                String passId = element.getGroupAdmin().getPassportID();
                if (passportIds.contains(passId)) throw new NotOriginalPassIdException();
                passportIds.add(passId);
            }
            collection.add(element);
        } finally {
            rwLock.writeLock().unlock();
        }
    }

    public int getMaxGroup() {
        rwLock.readLock().lock();
        try {
            return collection.stream()
                    .mapToInt(StudyGroup::getValue)
                    .max()
                    .orElse(0);
        } finally {
            rwLock.readLock().unlock();
        }
    }

    /**
     * Находит элемент коллекции по его ID.
     *
     * @param id ID необходимый для поиска.
     * @return элемент коллекции с заданным ID.
     * @throws ThereIsNoIdException когда в коллекции нет элемента с заданным ID.
     */
    public StudyGroup getElementById(int id) throws ThereIsNoIdException {
        rwLock.readLock().lock();
        try {
            for (StudyGroup studyGroup : collection) {
                if (studyGroup.getId() == id) {
                    return studyGroup;
                }
            }
        } finally {
            rwLock.readLock().unlock();
        }
        throw new ThereIsNoIdException();
    }

}
