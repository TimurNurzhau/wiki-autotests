package utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Читает настройки из файла src/test/resources/config.properties.
 * Доступ к значениям: ConfigReader.get("browser")
 */
public class ConfigReader {

    private static final Properties PROPERTIES = new Properties();

    // Статический блок выполняется один раз при первом обращении к классу
    static {
        // Загружаем файл из ресурсов (src/test/resources/config.properties)
        try (InputStream input = ConfigReader.class
                .getClassLoader()
                .getResourceAsStream("config.properties")) {

            if (input == null) {
                throw new RuntimeException(
                        "Файл config.properties не найден в src/test/resources");
            }
            PROPERTIES.load(input);

        } catch (IOException e) {
            throw new RuntimeException("Не удалось загрузить config.properties", e);
        }
    }

    /**
     * Возвращает значение по ключу.
     * Если ключа нет — бросает ошибку, чтобы не искать проблему потом.
     */
    public static String get(String key) {
        String value = PROPERTIES.getProperty(key);
        if (value == null) {
            throw new RuntimeException(
                    "В config.properties нет ключа: " + key);
        }
        return value.trim();
    }

    /**
     * Возвращает значение как int (для таймаутов и т.п.).
     */
    public static int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    /**
     * Возвращает значение как boolean.
     */
    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }
}