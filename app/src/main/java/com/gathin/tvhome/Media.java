package com.gathin.tvhome;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Ordering for the built-in and cached images in a slideshow. */
final class Media {
    private Media() {}

    /**
     * The files in a random order, for one round of the shuffle option. The picture named {@code last} is
     * never first, so a new round does not open with the picture the round before closed on.
     */
    static List<File> shuffled(List<File> files, String last, Random random) {
        List<File> round = new ArrayList<>(files);
        Collections.shuffle(round, random);
        if (round.size() > 1 && round.get(0).getName().equals(last)) {
            Collections.swap(round, 0, 1 + random.nextInt(round.size() - 1));
        }
        return round;
    }
}
