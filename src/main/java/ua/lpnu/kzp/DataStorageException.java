package ua.lpnu.kzp;

/** Повідомляє про помилку зберігання, розбору CSV або рефлексії. */
public class DataStorageException extends Exception {

    /**
     * Створює виняток із поясненням помилки.
     *
     * @param message опис помилки
     */
    public DataStorageException(String message) {
        super(message);
    }

    /**
     * Створює виняток із поясненням помилки та першопричиною.
     *
     * @param message опис помилки
     * @param cause вихідний виняток, який спричинив помилку
     */
    public DataStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
