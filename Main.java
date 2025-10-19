import java.io.*;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

public class Main {

    // Используем потоки для копирования файла
    private static void copyFileUsingStream(File source, File dest) throws IOException {
        InputStream is = null;
        OutputStream os = null;
        try {
            is = new FileInputStream(source);
            os = new FileOutputStream(dest);
            byte[] buffer = new byte[1024];
            int length;
            while ((length = is.read(buffer)) > 0) {
                os.write(buffer, 0, length);
            }
        } finally {
            if (is != null) is.close();
            if (os != null) os.close();
        }
    }

    // Используем FileChannel
    private static void copyFileUsingChannel(File source, File dest) throws IOException {
        FileChannel sourceChannel = null;
        FileChannel destChannel = null;
        try {
            sourceChannel = new FileInputStream(source).getChannel();
            destChannel = new FileOutputStream(dest).getChannel();
            destChannel.transferFrom(sourceChannel, 0, sourceChannel.size());
        } finally {
            if (sourceChannel != null) sourceChannel.close();
            if (destChannel != null) destChannel.close();
        }
    }

    // Используем класс Files
    private static void copyFileUsingJava7Files(File source, File dest) throws IOException {
        Files.copy(source.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    public static void main(String[] args) {
        try {
            System.out.println("Создание тестовых файлов");
            File file1 = new File("file1.txt");
            File file2 = new File("file2.txt");

            PrintWriter writer1 = new PrintWriter(new FileWriter(file1));
            for (int i = 0; i < 50000; i++) {
                writer1.println("Строка " + i + " в первом файле для тестирования копирования");
            }
            writer1.close();

            PrintWriter writer2 = new PrintWriter(new FileWriter(file2));
            for (int i = 0; i < 50000; i++) {
                writer2.println("Строка " + i + " во втором файле для тестирования копирования");
            }
            writer2.close();

            System.out.println("Файлы созданы: " + file1.getName() + " (" + file1.length() / 1024 + " KB), "
                    + file2.getName() + " (" + file2.length() / 1024 + " KB)");

            System.out.println("\nПОСЛЕДОВАТЕЛЬНОЕ КОПИРОВАНИЕ");

            long startSeq = System.nanoTime();

            // Копируем file1 способом 1 (Stream)
            copyFileUsingStream(file1, new File("seq_copy1_stream.txt"));
            System.out.println("Скопирован file1 -> seq_copy1_stream.txt (Stream)");

            // Копируем file2 способом 2 (FileChannel)
            copyFileUsingChannel(file2, new File("seq_copy2_channel.txt"));
            System.out.println("Скопирован file2 -> seq_copy2_channel.txt (FileChannel)");

            long endSeq = System.nanoTime();
            long durationSeq = endSeq - startSeq;

            System.out.println("Время последовательного копирования: " + durationSeq / 1_000_000 + " мс");

            System.out.println("\nПАРАЛЛЕЛЬНОЕ КОПИРОВАНИЕ");

            long startPar = System.nanoTime();

            Thread thread1 = new Thread(() -> {
                try {
                    copyFileUsingJava7Files(file1, new File("par_copy1_files.txt"));
                    System.out.println("Поток 1: Скопирован file1 -> par_copy1_files.txt (Files)");
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });

            Thread thread2 = new Thread(() -> {
                try {
                    copyFileUsingStream(file2, new File("par_copy2_stream.txt"));
                    System.out.println("Поток 2: Скопирован file2 -> par_copy2_stream.txt (Stream)");
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });

            thread1.start();
            thread2.start();
            thread1.join();
            thread2.join();

            long endPar = System.nanoTime();
            long durationPar = endPar - startPar;

            System.out.println("Время параллельного копирования: " + durationPar / 1_000_000 + " мс");

            System.out.println("\nСравнение");
            System.out.println("Последовательно: " + durationSeq / 1_000_000 + " мс");
            System.out.println("Параллельно: " + durationPar / 1_000_000 + " мс");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}