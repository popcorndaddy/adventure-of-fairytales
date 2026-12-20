package com.aof.industry.tests;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/** Marks an in-game test (a public static method taking a GameTestHelper). Ours, because Minecraft's own annotation loses
 *  its settings when the tests are converted to the game's names. Tests in one batch run side by side. */
@Retention(RetentionPolicy.RUNTIME)
@interface InGame {
    int ticks();
    String batch() default "main";
}
