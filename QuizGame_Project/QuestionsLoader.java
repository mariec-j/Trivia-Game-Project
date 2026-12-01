package QuizGame_Project_Final;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class QuestionsLoader {

    Map<Integer, List<String>> map =
            new HashMap<>();

    Map<Integer, Integer> correctAnswers =
            new HashMap<>();

    // Source code: Load provided Test Questions (relabeled)
    public void readFile() {
        readFile("src/QuizGame_Project/QUESTION_FOLDER/TEST_CASE.txt");
    }

    // QuestionLoader loads text files:
    public void readFile(String fileName) {
        map.clear();
        correctAnswers.clear();

        try {
            FileReader fileReader =
                    new FileReader(fileName);

            BufferedReader bufferedReader =
                    new BufferedReader(fileReader);

            int readerCount = 0;
            String line = "";

            while (true) {
                line = bufferedReader.readLine();

                if (line == null) {
                    break;
                }

                line = line.trim();

                if (line.isEmpty()) {
                    continue;
                }

                System.out.println(
                        readerCount + "\t" + line
                );

                int questionNumber =
                        readerCount / 5 + 1;

                if (readerCount % 5 == 0) {
                    map.put(
                            questionNumber,
                            new ArrayList<>()
                    );
                }

                // Loader checks for answer with '*' for CORRECT ANSWER
                if (line.startsWith("*")) {
                    line = line.substring(1).trim();

                    int answerIndex =
                            map.get(questionNumber).size() - 1;

                    correctAnswers.put(
                            questionNumber,
                            answerIndex
                    );
                }

                map.get(questionNumber).add(line);

                readerCount++;
                // readCounter = readCount + 1
            }

            bufferedReader.close();

        } catch (FileNotFoundException e) {
            System.out.println(
                    "The file was not found"
            );

        } catch (IOException e) {
            System.out.println(
                    "IO Exception"
            );
        }
    }

    public Map<Integer, List<String>> getMap() {
        return map;
    }

    // Now stores the correct answer index for each question:
    public Map<Integer, Integer> getCorrectAnswers() {
        return correctAnswers;
    }
}
