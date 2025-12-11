package nimonscooked.view;


import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import java.net.URL;

public class AudioManager {
    private static AudioManager instance;
    private MediaPlayer musicPlayer;
    private boolean musicEnabled = true;
    private boolean sfxEnabled = true;
    private double musicVolume = 0.4;
    private double sfxVolume = 0.7;
    
    private AudioManager() {
    }
    
    public static AudioManager getInstance() {
        if (instance == null) {
            instance = new AudioManager();
        }
        return instance;
    }
    
    public void playMusic(String musicName) {
        try {
            if (!musicEnabled) return;
            
            if (musicPlayer != null) {
                musicPlayer.stop();
            }
            
            URL resource = getClass().getResource("/audio/music/" + musicName);
            if (resource == null) {
                System.err.println("[AUDIO] Music file not found: " + musicName);
                return;
            }
            
            Media media = new Media(resource.toString());
            musicPlayer = new MediaPlayer(media);
            musicPlayer.setVolume(musicVolume);
            musicPlayer.setCycleCount(MediaPlayer.INDEFINITE); 
            // Loop
            musicPlayer.play();
            
            System.out.println("[AUDIO] Playing music: " + musicName);
        } catch (Exception e) {
            System.err.println("[AUDIO] Error playing music: " + e.getMessage());
        }
    }
    
    public void stopMusic() {
        if (musicPlayer != null) {
            musicPlayer.stop();
        }
    }
    
    public void pauseMusic() {
        if (musicPlayer != null) {
            musicPlayer.pause();
        }
    }
    
    public void resumeMusic() {
        if (musicPlayer != null && musicEnabled) {
            musicPlayer.play();
        }
    }
    
    public void playSFX(String sfxName) {
        try {
            if (!sfxEnabled) return;
            
            URL resource = getClass().getResource("/audio/sfx/" + sfxName);
            if (resource == null) {
                System.err.println("[AUDIO] SFX file not found: " + sfxName);
                return;
            }
            
            Media media = new Media(resource.toString());
            MediaPlayer player = new MediaPlayer(media);
            player.setVolume(sfxVolume);
            
            player.setOnEndOfMedia(() -> player.dispose());
            
            player.play();
        } catch (Exception e) {
            System.err.println("[AUDIO] Error playing SFX: " + e.getMessage());
        }
    }
    
    // Volume
    public void setMusicVolume(double volume) {
        this.musicVolume = Math.max(0.0, Math.min(1.0, volume));
        if (musicPlayer != null) {
            musicPlayer.setVolume(musicVolume);
        }
    }
    
    public void setSFXVolume(double volume) {
        this.sfxVolume = Math.max(0.0, Math.min(1.0, volume));
    }
    
    // Enable
    public void setMusicEnabled(boolean enabled) {
        this.musicEnabled = enabled;
        if (!enabled && musicPlayer != null) {
            musicPlayer.pause();
        } else if (enabled && musicPlayer != null) {
            musicPlayer.play();
        }
    }
    
    public void setSFXEnabled(boolean enabled) {
        this.sfxEnabled = enabled;
    }
}





