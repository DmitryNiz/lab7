package server.commands;

import server.DAO.StudyGroupDAO;
import server.utility.CollectionManager;

/**
 * Класс описывающий команды работающие с коллекцией.
 * Наследуется от Command.
 *
 * @author DmitryNiz
 * @see Command
 */
public class CollectionCommand extends Command {
    private final StudyGroupDAO sdao;
    private final CollectionManager collectionManager;

    public CollectionCommand(String name, String description, CollectionManager collectionManager) {
        super(name, description);
        this.collectionManager = collectionManager;
        this.sdao = new StudyGroupDAO(collectionManager);
    }

    /**
     * @return экземпляр класса CollectionManager в котором храниться коллекция элементов
     */
    public CollectionManager getCollectionManager() {
        return collectionManager;
    }

    public StudyGroupDAO getSdao() {
        return sdao;
    }
}
