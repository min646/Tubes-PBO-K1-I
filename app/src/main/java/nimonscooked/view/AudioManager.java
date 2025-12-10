package nimonscooked.view;

<<<<<<< Updated upstream
import javafx.scene.media.AudioClip;
=======
>>>>>>> Stashed changes
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import java.net.URL;

<<<<<<< Updated upstream
public class AudioManager {
    
    private static AudioManager instance;
    
    private MediaPlayer bgmPlayer;
    
    private double musicVolume = 0.3;
    private double sfxVolume = 0.7;
    private boolean isMuted = false;
=======
/**
 * Audio Manager - singleton for managing game music and sound effects
 */
public class AudioManager {
    private static AudioManager instance;
    private MediaPlayer musicPlayer;
    private boolean musicEnabled = true;
    private boolean sfxEnabled = true;
    private double musicVolume = 0.4;
    private double sfxVolume = 0.7;
>>>>>>> Stashed changes
    
    private AudioManager() {
    }
    
    public static AudioManager getInstance() {
        if (instance == null) {
            instance = new AudioManager();
        }
        return instance;
    }
    
<<<<<<< Updated upstream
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
=======
    /**
     * Play background music (loops indefinitely)
     */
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
            musicPlayer.setCycleCount(MediaPlayer.INDEFINITE); // Loop
            musicPlayer.play();
            
            System.out.println("[AUDIO] Playing music: " + musicName);
        } catch (Exception e) {
            System.err.println("[AUDIO] Error playing music: " + e.getMessage());
        }
    }
    
    /**
     * Stop background music
     */
    public void stopMusic() {
        if (musicPlayer != null) {
            musicPlayer.stop();
        }
    }
    
    /**
     * Pause background music
     */
    public void pauseMusic() {
        if (musicPlayer != null) {
            musicPlayer.pause();
        }
    }
    
    /**
     * Resume background music
     */
    public void resumeMusic() {
        if (musicPlayer != null && musicEnabled) {
            musicPlayer.play();
        }
    }
    
    /**
     * Play sound effect (one-shot)
     */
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
    
    /**
     * Set music volume (0.0 to 1.0)
     */
    public void setMusicVolume(double volume) {
        this.musicVolume = Math.max(0.0, Math.min(1.0, volume));
        if (musicPlayer != null) {
            musicPlayer.setVolume(musicVolume);
        }
    }
    
    /**
     * Set SFX volume (0.0 to 1.0)
     */
    public void setSFXVolume(double volume) {
        this.sfxVolume = Math.max(0.0, Math.min(1.0, volume));
    }
    
    /**
     * Enable/disable music
     */
    public void setMusicEnabled(boolean enabled) {
        this.musicEnabled = enabled;
        if (!enabled && musicPlayer != null) {
            musicPlayer.pause();
        } else if (enabled && musicPlayer != null) {
            musicPlayer.play();
        }
    }
    
    /**
     * Enable/disable SFX
     */
    public void setSFXEnabled(boolean enabled) {
        this.sfxEnabled = enabled;
    }
    
    // Getters
    public boolean isMusicEnabled() { return musicEnabled; }
    public boolean isSFXEnabled() { return sfxEnabled; }
    public double getMusicVolume() { return musicVolume; }
    public double getSFXVolume() { return sfxVolume; }
}
>>>>>>> Stashed changes
