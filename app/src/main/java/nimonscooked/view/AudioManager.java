package nimonscooked.view;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import java.net.URL;

public class AudioManager {
    
    private static AudioManager instance;
    
    private MediaPlayer bgmPlayer;
    
    private double musicVolume = 0.3;
    private double sfxVolume = 0.7;
    private boolean isMuted = false;
    
    private AudioManager() {
    }
    
    public static AudioManager getInstance() {
        if (instance == null) {
            instance = new AudioManager();
        }
        return instance;
    }
    
    public void playMusic(String fileName) {
        if (isMuted) return;
        
        try {
            stopMusic();
            
            URL resource = getClass().getResource("/audio/music/" + fileName);
            if (resource == null) {
                System.out.println("[Audio] Musik tidak ditemukan");
                return;
            }
            
            Media media = new Media(resource.toExternalForm());
            bgmPlayer = new MediaPlayer(media);
            bgmPlayer.setVolume(musicVolume);
            bgmPlayer.setCycleCount(MediaPlayer.INDEFINITE);
            // Loop
            bgmPlayer.play();
            
        } catch (Exception e) {
            System.err.println("[Audio] Gagal memutar musik");
        }
    }
    
    public void playSFX(String fileName) {
        if (isMuted) return;
        
        try {
            URL resource = getClass().getResource("/audio/sfx/" + fileName);
            if (resource == null) {
                return;
            }
            
            AudioClip clip = new AudioClip(resource.toExternalForm());
            clip.setVolume(sfxVolume);
            clip.play();
            
        } catch (Exception e) {
            System.err.println("[Audio] Gagal play SFX: " + e.getMessage());
        }
    }
    
    public void stopMusic() {
        if (bgmPlayer != null) {
            bgmPlayer.stop();
        }
    }
    
    public void pauseMusic() {
        if (bgmPlayer != null) {
            bgmPlayer.pause();
        }
    }
    
    public void resumeMusic() {
        if (bgmPlayer != null && !isMuted) {
            bgmPlayer.play();
        }
    }
    
    //Setting
    public void setMute(boolean mute) {
        this.isMuted = mute;
        if (mute) {
            pauseMusic();
        } else {
            resumeMusic();
        }
    }
    
    public void setMusicVolume(double volume) {
        this.musicVolume = Math.max(0, Math.min(1, volume));
        if (bgmPlayer != null) {
            bgmPlayer.setVolume(this.musicVolume);
        }
    }
    
    public void setSfxVolume(double volume) {
        this.sfxVolume = Math.max(0, Math.min(1, volume));
    }
}