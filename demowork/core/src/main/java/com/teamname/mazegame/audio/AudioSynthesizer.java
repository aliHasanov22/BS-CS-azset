package com.teamname.mazegame.audio;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/**
 * Procedural synthesizer generating 16-bit 44.1kHz PCM WAV audio assets.
 */
public class AudioSynthesizer {
    private static final int SAMPLE_RATE = 44100;

    public static void main(String[] args) {
        String outputDir = "assets/audio";
        if (args.length > 0) {
            outputDir = args[0];
        }
        new File(outputDir).mkdirs();

        generateMenuMusic(new File(outputDir, "music_menu.wav"));
        generateGameplayMusic(new File(outputDir, "music_gameplay.wav"));
        generateVictoryMusic(new File(outputDir, "music_victory.wav"));
        generateDefeatMusic(new File(outputDir, "music_defeat.wav"));

        generateHurtSfx(new File(outputDir, "sfx_hurt.wav"));
        generateKeySfx(new File(outputDir, "sfx_key.wav"));
        generateUnlockSfx(new File(outputDir, "sfx_unlock.wav"));
        generateTrapSfx(new File(outputDir, "sfx_trap.wav"));
        generateClickSfx(new File(outputDir, "sfx_click.wav"));

        System.out.println("All audio assets successfully synthesized into: " + outputDir);
    }

    private static void writeWav(File file, short[] samples) {
        try (FileOutputStream fos = new FileOutputStream(file)) {
            int subChunk2Size = samples.length * 2;
            int chunkSize = 36 + subChunk2Size;

            byte[] header = new byte[44];
            header[0] = 'R'; header[1] = 'I'; header[2] = 'F'; header[3] = 'F';
            header[4] = (byte) (chunkSize & 0xff);
            header[5] = (byte) ((chunkSize >> 8) & 0xff);
            header[6] = (byte) ((chunkSize >> 16) & 0xff);
            header[7] = (byte) ((chunkSize >> 24) & 0xff);
            header[8] = 'W'; header[9] = 'A'; header[10] = 'V'; header[11] = 'E';
            header[12] = 'f'; header[13] = 'm'; header[14] = 't'; header[15] = ' ';
            header[16] = 16; header[17] = 0; header[18] = 0; header[19] = 0; // Subchunk1Size (16 for PCM)
            header[20] = 1; header[21] = 0; // AudioFormat (1 for PCM)
            header[22] = 1; header[23] = 0; // NumChannels (1 = Mono)
            header[24] = (byte) (SAMPLE_RATE & 0xff);
            header[25] = (byte) ((SAMPLE_RATE >> 8) & 0xff);
            header[26] = (byte) ((SAMPLE_RATE >> 16) & 0xff);
            header[27] = (byte) ((SAMPLE_RATE >> 24) & 0xff);
            int byteRate = SAMPLE_RATE * 2;
            header[28] = (byte) (byteRate & 0xff);
            header[29] = (byte) ((byteRate >> 8) & 0xff);
            header[30] = (byte) ((byteRate >> 16) & 0xff);
            header[31] = (byte) ((byteRate >> 24) & 0xff);
            header[32] = 2; header[33] = 0; // BlockAlign (2 bytes)
            header[34] = 16; header[35] = 0; // BitsPerSample (16 bits)
            header[36] = 'd'; header[37] = 'a'; header[38] = 't'; header[39] = 'a';
            header[40] = (byte) (subChunk2Size & 0xff);
            header[41] = (byte) ((subChunk2Size >> 8) & 0xff);
            header[42] = (byte) ((subChunk2Size >> 16) & 0xff);
            header[43] = (byte) ((subChunk2Size >> 24) & 0xff);

            fos.write(header);
            for (short s : samples) {
                fos.write(s & 0xff);
                fos.write((s >> 8) & 0xff);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void generateMenuMusic(File file) {
        float duration = 6.0f;
        int totalSamples = (int) (SAMPLE_RATE * duration);
        short[] samples = new short[totalSamples];
        double[] notes = {220.0, 261.63, 329.63, 392.0, 349.23, 261.63}; // A3, C4, E4, G4, F4, C4

        for (int i = 0; i < totalSamples; i++) {
            double t = (double) i / SAMPLE_RATE;
            int noteIndex = (int) (t / 1.0) % notes.length;
            double freq = notes[noteIndex];
            double envelope = Math.exp(-(t % 1.0) * 2.5);
            double sampleVal = Math.sin(2.0 * Math.PI * freq * t) * envelope * 0.4;
            sampleVal += Math.sin(2.0 * Math.PI * (freq * 0.5) * t) * 0.25; // Sub-octave drone
            samples[i] = (short) (sampleVal * 32767.0);
        }
        writeWav(file, samples);
    }

    private static void generateGameplayMusic(File file) {
        float duration = 8.0f;
        int totalSamples = (int) (SAMPLE_RATE * duration);
        short[] samples = new short[totalSamples];
        double[] bassLine = {146.83, 146.83, 174.61, 130.81, 146.83, 164.81, 174.61, 196.0}; // D3, D3, F3, C3, D3, E3, F3, G3

        for (int i = 0; i < totalSamples; i++) {
            double t = (double) i / SAMPLE_RATE;
            int step = (int) (t / 0.5) % 16;
            double freq = bassLine[(step / 2) % bassLine.length];
            double beatProgress = (t % 0.5) / 0.5;

            double bassEnv = Math.exp(-beatProgress * 4.0);
            double bass = Math.sin(2.0 * Math.PI * freq * t) * bassEnv * 0.45;

            // Rhythmic pulse tick
            double tick = (beatProgress < 0.05) ? (Math.random() - 0.5) * 0.2 : 0.0;
            // Ambient drone
            double drone = Math.sin(2.0 * Math.PI * 73.42 * t) * 0.2; // D2 drone

            double sampleVal = bass + tick + drone;
            samples[i] = (short) (Math.max(-1.0, Math.min(1.0, sampleVal)) * 32767.0);
        }
        writeWav(file, samples);
    }

    private static void generateVictoryMusic(File file) {
        float duration = 3.5f;
        int totalSamples = (int) (SAMPLE_RATE * duration);
        short[] samples = new short[totalSamples];
        double[] notes = {261.63, 329.63, 392.0, 523.25}; // C4, E4, G4, C5

        for (int i = 0; i < totalSamples; i++) {
            double t = (double) i / SAMPLE_RATE;
            int noteIndex = Math.min(notes.length - 1, (int) (t / 0.7));
            double freq = notes[noteIndex];
            double env = Math.exp(-(t % 0.7) * 2.0);
            double sampleVal = Math.sin(2.0 * Math.PI * freq * t) * env * 0.5;
            sampleVal += Math.sin(2.0 * Math.PI * (freq * 1.5) * t) * env * 0.25; // Fifth overtone
            samples[i] = (short) (sampleVal * 32767.0);
        }
        writeWav(file, samples);
    }

    private static void generateDefeatMusic(File file) {
        float duration = 3.0f;
        int totalSamples = (int) (SAMPLE_RATE * duration);
        short[] samples = new short[totalSamples];
        double[] notes = {220.0, 207.65, 196.0, 185.0}; // A3, G#3, G3, F#3 (descending somber)

        for (int i = 0; i < totalSamples; i++) {
            double t = (double) i / SAMPLE_RATE;
            int noteIndex = Math.min(notes.length - 1, (int) (t / 0.75));
            double freq = notes[noteIndex];
            double env = Math.exp(-(t % 0.75) * 2.0);
            double sampleVal = Math.sin(2.0 * Math.PI * freq * t) * env * 0.45;
            samples[i] = (short) (sampleVal * 32767.0);
        }
        writeWav(file, samples);
    }

    private static void generateHurtSfx(File file) {
        float duration = 0.22f;
        int totalSamples = (int) (SAMPLE_RATE * duration);
        short[] samples = new short[totalSamples];

        for (int i = 0; i < totalSamples; i++) {
            double t = (double) i / SAMPLE_RATE;
            double progress = t / duration;
            double freq = 240.0 * (1.0 - progress * 0.7); // Pitch drop
            double noise = (Math.random() - 0.5) * 0.6 * (1.0 - progress);
            double tone = Math.sin(2.0 * Math.PI * freq * t) * 0.5 * (1.0 - progress);
            samples[i] = (short) ((tone + noise) * 32767.0);
        }
        writeWav(file, samples);
    }

    private static void generateKeySfx(File file) {
        float duration = 0.35f;
        int totalSamples = (int) (SAMPLE_RATE * duration);
        short[] samples = new short[totalSamples];

        for (int i = 0; i < totalSamples; i++) {
            double t = (double) i / SAMPLE_RATE;
            double progress = t / duration;
            double env = Math.exp(-progress * 5.0);
            double chime = Math.sin(2.0 * Math.PI * 1318.51 * t) * 0.4 + // E6
                           Math.sin(2.0 * Math.PI * 1760.0 * t) * 0.35;  // A6
            samples[i] = (short) (chime * env * 32767.0);
        }
        writeWav(file, samples);
    }

    private static void generateUnlockSfx(File file) {
        float duration = 0.55f;
        int totalSamples = (int) (SAMPLE_RATE * duration);
        short[] samples = new short[totalSamples];

        for (int i = 0; i < totalSamples; i++) {
            double t = (double) i / SAMPLE_RATE;
            double progress = t / duration;
            double env = Math.exp(-progress * 3.5);
            double lowRumble = Math.sin(2.0 * Math.PI * 85.0 * t) * 0.4;
            double chime = Math.sin(2.0 * Math.PI * 880.0 * t) * 0.4;
            samples[i] = (short) ((lowRumble + chime) * env * 32767.0);
        }
        writeWav(file, samples);
    }

    private static void generateTrapSfx(File file) {
        float duration = 0.18f;
        int totalSamples = (int) (SAMPLE_RATE * duration);
        short[] samples = new short[totalSamples];

        for (int i = 0; i < totalSamples; i++) {
            double t = (double) i / SAMPLE_RATE;
            double progress = t / duration;
            double env = Math.exp(-progress * 8.0);
            double metallic = Math.sin(2.0 * Math.PI * 650.0 * t) * 0.5 + (Math.random() - 0.5) * 0.5;
            samples[i] = (short) (metallic * env * 32767.0);
        }
        writeWav(file, samples);
    }

    private static void generateClickSfx(File file) {
        float duration = 0.04f;
        int totalSamples = (int) (SAMPLE_RATE * duration);
        short[] samples = new short[totalSamples];

        for (int i = 0; i < totalSamples; i++) {
            double t = (double) i / SAMPLE_RATE;
            double progress = t / duration;
            double env = 1.0 - progress;
            double sample = Math.sin(2.0 * Math.PI * 1200.0 * t) * env * 0.4;
            samples[i] = (short) (sample * 32767.0);
        }
        writeWav(file, samples);
    }
}
