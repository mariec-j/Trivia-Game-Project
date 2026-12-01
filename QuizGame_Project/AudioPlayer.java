package QuizGame_Project_Final;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

import java.io.File;
import java.io.IOException;

public class AudioPlayer {

    private Clip backgroundMusic;

    public void startBackgroundMusic(String fileName) {
        stopBackgroundMusic();

        try (AudioInputStream audioStream =
                     AudioSystem.getAudioInputStream(
                             new File(fileName)
                     )) {

            backgroundMusic = AudioSystem.getClip();
            backgroundMusic.open(audioStream);
            backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY);
            backgroundMusic.start();

        } catch (UnsupportedAudioFileException |
                 IOException |
                 LineUnavailableException exception) {

            System.out.println(
                    "Could not play background music: "
                            + fileName
            );
        }
    }

    public void stopBackgroundMusic() {
        if (backgroundMusic != null) {
            backgroundMusic.stop();
            backgroundMusic.close();
            backgroundMusic = null;
        }
    }

    public static void playSoundEffect(String fileName) {
        try (AudioInputStream audioStream =
                     AudioSystem.getAudioInputStream(
                             new File(fileName)
                     )) {

            Clip soundEffect = AudioSystem.getClip();
            soundEffect.open(audioStream);

            soundEffect.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    soundEffect.close();
                }
            });

            soundEffect.start();

        } catch (UnsupportedAudioFileException |
                 IOException |
                 LineUnavailableException exception) {

            System.out.println(
                    "Could not play sound effect: "
                            + fileName
            );
        }
    }
}
