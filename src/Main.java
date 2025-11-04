
import java.io.File;                        // Для работы с файлами
import java.io.IOException;                  // Для обработки исключений ввода-вывода
import java.util.ArrayList;                  // Для создания динамического списка команд
import java.io.BufferedReader;               // Для чтения данных из консоли с буферизацией
import java.io.InputStreamReader;            // Читает байты из System.in и преобразует в символы
import java.util.concurrent.TimeUnit;        // Для удобного задания таймаутов

public class Main {
    public static void main(String[] args) {
        // Используем try-with-resources для автоматического закрытия BufferedReader
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in))) {

            // Запрос имени исполняемого файла у пользователя
            System.out.println("Введите имя исполняемого файла (например, cmd.exe):");
            String executableName = reader.readLine();

            // Запрос аргументов командной строки (одной строкой, разделенной пробелами)
            System.out.println("Введите аргументы для процесса (разделённые пробелами, если есть):");
            String argumentsLine = reader.readLine();
            // Разбиваем строку на массив аргументов
            String[] arguments = argumentsLine.trim().isEmpty() ? new String[0] : argumentsLine.split(" ");

            // Спрашиваем, нужно ли перенаправлять вывод в файл
            System.out.println("Перенаправить вывод в файл? (да/нет)");
            String redirectAnswer = reader.readLine();

            File outputFile = null;
            if (redirectAnswer.equalsIgnoreCase("да")) {
                // Запрашиваем путь к файлу для вывода
                System.out.println("Введите путь к файлу для перенаправления вывода:");
                String outputFilePath = reader.readLine();
                outputFile = new File(outputFilePath);
            }

            // Формируем список команд для запуска
            ArrayList<String> commandList = new ArrayList<>();
            commandList.add(executableName);
            for (String arg : arguments) {
                // Добавляем аргументы (предотвращаем добавление пустых строк)
                if (!arg.isEmpty()) {
                    commandList.add(arg);
                }
            }

            System.out.println("Команда для запуска: " + commandList);

            // Создаем процесс с помощью ProcessBuilder
            ProcessBuilder builder = new ProcessBuilder(commandList);

            // Если указан файл вывода, перенаправляем вывод процесса туда
            if (outputFile != null) {
                try {
                    builder.redirectOutput(outputFile);
                } catch (SecurityException se) {
                    // Защита: если нет доступа к файлу - сообщаем и прерываем программу
                    System.err.println("Ошибка доступа к файлу: " + se.getMessage());
                    return;
                } catch (IllegalArgumentException iae) {
                    // Защита: если путь к файлу некорректный - сообщаем и прерываем программу
                    System.err.println("Неверный аргумент для файла: " + iae.getMessage());
                    return;
                }
            }

            // Запуск
            Process process = builder.start();
            System.out.println("Процесс " + executableName + " запущен с PID: " + process.pid());

            // Запрос завершения процесса
            System.out.println("Завершить процесс? (да/нет)");
            String killAnswer = reader.readLine();

            if (killAnswer.equalsIgnoreCase("да")) {
                // Принудительно тормозим процесс
                process.destroyForcibly();
                try {
                    // Ждем максимум 5 секунд, чтобы процесс завершился
                    process.waitFor(5, TimeUnit.SECONDS);
                    if (!process.isAlive()) {
                        System.out.println("Процесс " + executableName + " завершен.");
                    } else {
                        System.out.println("Процесс " + executableName + " не удалось завершить.");
                    }
                } catch (InterruptedException ie) {
                    System.err.println("Ожидание завершения прервано: " + ie.getMessage());
                }
            } else {
                // Если пользователь не хочет завершать процесс
                System.out.println("Процесс " + executableName + " оставлен работающим.");
            }

        } catch (IOException e) {
            // Обработка ошибок ввода-вывода в целом
            System.err.println("Ошибка: " + e.getMessage());
        }
    }
}
