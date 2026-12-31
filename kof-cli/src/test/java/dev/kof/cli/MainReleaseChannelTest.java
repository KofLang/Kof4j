package dev.kof.cli;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * D-RELEASE-CADENCE: the RC line's version strings (`1.0.0-RC-1`, ...) must
 * report the release-candidate channel — the old endsWith checks saw only
 * `-rc` and classified `1.0.0-RC-1` as stable.
 */
class MainReleaseChannelTest {

    @Test
    void rcVersionsReportTheReleaseCandidateChannel() {
        assertEquals("release-candidate", Main.releaseChannel("1.0.0-RC-1"));
        assertEquals("release-candidate", Main.releaseChannel("1.0.0-RC-2"));
        assertEquals("release-candidate", Main.releaseChannel("1.0.0-rc"));
        assertEquals("release-candidate", Main.releaseChannel("1.0.0-rc1"));
    }

    @Test
    void alphaBetaAndStableKeepTheirChannels() {
        assertEquals("alpha", Main.releaseChannel("0.3.0-alpha"));
        assertEquals("beta", Main.releaseChannel("0.5.0-beta"));
        assertEquals("stable", Main.releaseChannel("0.9.0"));
        assertEquals("stable", Main.releaseChannel("1.0.0"));
    }
}
