import java.util.Random;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public class ArrayBlocKingQueue {

    public static final int TEXT_COUNT = 10_000;
    public static final int TEXT_LENGTH = 100_000;
    public static final String LETTERS = "abc";

    public static void main(String[] args) throws InterruptedException {

        BlockingQueue<String> textsA = new ArrayBlockingQueue<>(100);
        BlockingQueue<String> textsB = new ArrayBlockingQueue<>(100);
        BlockingQueue<String> textsC = new ArrayBlockingQueue<>(100);

        new Thread(() -> {
            for (int i = 0; i < TEXT_COUNT; i++) {
                String text = generateText(LETTERS, TEXT_LENGTH);
                try {
                    textsA.put(text);
                    textsB.put(text);
                    textsC.put(text);
                    // Thread.sleep(100);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }).start();

        Thread findA = getThread(textsA, 'a');
        Thread findB = getThread(textsB, 'b');
        Thread findC = getThread(textsC, 'c');

        findA.start();
        findB.start();
        findC.start();

        findA.join();
        findB.join();
        findC.join();

    }

    public static Thread getThread(BlockingQueue<String> queue, char letter) {
        return new Thread(() -> {
            int max = count(queue, letter);
            System.out.println("Максимальное количество символов " + letter + " = " + max);
        });
    }

    public static int count(BlockingQueue<String> queue, char letter) {
        int count = 0;
        int max = 0;
        String text;
        try {
            while (true) {
                text = queue.take();
                for (char c : text.toCharArray()) {
                    if (c == letter) {
                        count++;
                    }
                }
                if (count > max) {
                    max = count;
                }
                count = 0;
                return max;
            }
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }


    public static String generateText(String letters, int length) {
        Random random = new Random();
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < length; i++) {
            text.append(letters.charAt(random.nextInt(letters.length())));
        }
        return text.toString();
    }
}
