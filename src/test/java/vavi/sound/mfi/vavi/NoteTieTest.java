/*
 * Copyright (c) 2026 by Naohide Sano, All rights reserved.
 *
 * Programmed by Naohide Sano
 */

package vavi.sound.mfi.vavi;

import java.util.ArrayList;
import java.util.List;
import javax.sound.midi.MidiEvent;
import javax.sound.midi.ShortMessage;

import org.junit.jupiter.api.Test;
import vavi.sound.mfi.MfiEvent;
import vavi.sound.mfi.Sequence;
import vavi.sound.mfi.Track;

import static org.junit.jupiter.api.Assertions.assertEquals;


/**
 * Notes on a key still sounding: the rest of a long note, or one struck again.
 *
 * @author <a href="mailto:umjammer@gmail.com">Naohide Sano</a> (nsano)
 * @version 0.00 2026-12-22 nsano initial version <br>
 */
class NoteTieTest {

    /** @param notes delta, gate time, velocity */
    private static List<String> convert(int[]... notes) throws Exception {
        Sequence sequence = new Sequence();
        Track track = sequence.createTrack();
        for (int[] n : notes) {
            VaviNoteMessage note = new VaviNoteMessage();
            note.setDelta(n[0]);
            note.setVoice(0);
            note.setNote(15);
            note.setGateTime(n[1]);
            note.setVelocity(n[2]);
            track.add(new MfiEvent(note, 0));
        }
        javax.sound.midi.Track midi = new VaviMfiMidiConverter().toMidiSequence(sequence).getTracks()[0];
        List<String> result = new ArrayList<>();
        for (int i = 0; i < midi.size(); i++) {
            MidiEvent event = midi.get(i);
            if (event.getMessage() instanceof ShortMessage m) {
                result.add((m.getCommand() == ShortMessage.NOTE_ON ? "on " : "off ") + event.getTick());
            }
        }
        return result;
    }

    @Test
    void aNoteLongerThanAGateTimeIsOne() throws Exception {
        assertEquals(List.of("on 0", "off 608"), convert(new int[] {0, 255, 63}, new int[] {254, 255, 63}, new int[] {254, 100, 63}));
    }

    @Test
    void aNoteOnAKeySoundingIsStruck() throws Exception {
        assertEquals(List.of("on 0", "on 168", "off 192", "off 216"), convert(new int[] {0, 192, 63}, new int[] {168, 48, 63}));
    }

    @Test
    void aSilentNoteReleasesNothing() throws Exception {
        assertEquals(List.of("on 0", "off 192"), convert(new int[] {0, 192, 63}, new int[] {48, 0, 0}));
    }
}
