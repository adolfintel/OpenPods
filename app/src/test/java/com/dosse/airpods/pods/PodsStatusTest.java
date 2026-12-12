package com.dosse.airpods.pods;

import static org.junit.Assert.assertEquals;

import com.dosse.airpods.pods.models.RegularPods;

import org.junit.Test;

/**
 * Model detection and battery parsing for {@link PodsStatus}.
 *
 * <p>
 * The AirPods 5 fixtures are real 27-byte proximity-pairing adverts (manufacturer
 * data for company ID 76, as hex). They were published with CAPod
 * (https://github.com/d4rken-org/capod/pull/715, captured in issue #713), and the
 * expected values match CAPod's own decoded assertions for each sample.
 * <p>
 * Battery levels use the raw 0-10 scale from the advert (15 = not connected).
 */
public class PodsStatusTest {

    private static final int DISCONNECTED = Pod.DISCONNECTED_STATUS;

    // --- AirPods 5, USB-C case (model ID 3620) ---

    @Test
    public void airPods5_inCase_lidOpen() {
        assertDualPods("07190136201599F9510004FB0F0C6533511ACE8F0432669BD1BD4E", "airpods5",
                9, 9, 9, true, true, true, false, false);
    }

    @Test
    public void airPods5_inCase_lidOpen_otherPodBroadcasting() {
        // Flip bit is clear here, so left/right are read from swapped nibbles.
        assertDualPods("07190136207599F9510004FEFE67AABABE80C9C32E81109ECDA746", "airpods5",
                9, 9, 9, true, true, true, false, false);
    }

    @Test
    public void airPods5_inCase_lidClosed() {
        assertDualPods("07190136201599F9590004E15E66156F0B369AC6174356B734287D", "airpods5",
                9, 9, 9, true, true, true, false, false);
    }

    @Test
    public void airPods5_disconnected() {
        assertDualPods("07190136201499F9580000C8843FAEC51715923A14B66531846686", "airpods5",
                9, 9, 9, true, true, true, false, false);
    }

    // --- AirPods 5, Wireless Charging Case (model ID 3020) ---

    @Test
    public void airPods5Wireless_inCase_lidClosed() {
        assertDualPods("071901302055A9B95A00047E88A73554C234414C46EC239EBDA614", "airpods5wireless",
                10, 9, 9, true, true, false, false, false);
    }

    @Test
    public void airPods5Wireless_inCase_lidOpen_linkDropped() {
        assertDualPods("0719013020259AB95300002A46EAD25AA63338D82369BD57C965F7", "airpods5wireless",
                10, 9, 9, true, true, false, false, false);
    }

    @Test
    public void airPods5Wireless_onePodWorn_oneCharging() {
        assertDualPods("071901302013A9A913000455945" + "9C61CC96D134FEAD95271AEEBE4", "airpods5wireless",
                10, 9, 9, true, false, false, false, true);
    }

    @Test
    public void airPods5Wireless_bothPodsWorn() {
        assertDualPods("07190130200BA98F130005EADB3C0E2E0942A722FFB6CDD7FDE81A", "airpods5wireless",
                10, 9, DISCONNECTED, false, false, false, true, true);
    }

    // --- Regression guard: existing model IDs keep resolving to the same model ---

    @Test
    public void existingModelIds_resolveUnchanged() {
        String[][] cases = {
                {"0220", "airpods1"},
                {"0F20", "airpods2"},
                {"1320", "airpods3"},
                {"0E20", "airpodspro"},
                {"1420", "airpodspro2"},
                {"2420", "airpodspro2"},
                {"2720", "airpodspro3"},
                {"0520", "beatsx"},
                {"1020", "beatsflex"},
                {"0620", "beatssolo3"},
                {"0320", "powerbeats3"},
                // Branches keyed only on char 7
                {"0A20", "airpodsmax"},
                {"0B20", "powerbeatspro"},
                {"0920", "beatsstudio3"},
        };
        for (String[] c : cases) {
            assertEquals("model for ID " + c[0], c[1], new PodsStatus(synthetic(c[0])).getAirpods().getModel());
        }
    }

    @Test
    public void unknownModelId_fallsBackToUnknown() {
        assertEquals("unknown", new PodsStatus(synthetic("FF20")).getAirpods().getModel());
    }

    // --- helpers ---

    /**
     * A 27-byte advert: prefix 0719 01, the model ID at chars 6-9, flip bit clear, nobody in ear,
     * left and right pods at level 10, nothing charging, case at level 10, the rest zero.
     */
    private static String synthetic(String modelId) {
        String s = "071901" + modelId + "00" + "AA" + "0A";
        StringBuilder sb = new StringBuilder(s);
        while (sb.length() < 54) sb.append('0');
        return sb.toString();
    }

    private static void assertDualPods(String hex, String model,
                                       int left, int right, int caseLevel,
                                       boolean chargeLeft, boolean chargeRight, boolean chargeCase,
                                       boolean inEarLeft, boolean inEarRight) {
        assertEquals("advert length", 54, hex.length());
        PodsStatus status = new PodsStatus(hex);
        assertEquals("model", model, status.getAirpods().getModel());

        RegularPods pods = (RegularPods) status.getAirpods();
        Pod l = pods.getPod(RegularPods.LEFT);
        Pod r = pods.getPod(RegularPods.RIGHT);
        Pod c = pods.getPod(RegularPods.CASE);

        assertEquals("left battery", left, l.getStatus());
        assertEquals("right battery", right, r.getStatus());
        assertEquals("case battery", caseLevel, c.getStatus());
        assertEquals("left charging", chargeLeft, l.isCharging());
        assertEquals("right charging", chargeRight, r.isCharging());
        assertEquals("case charging", chargeCase, c.isCharging());
        assertEquals("left in ear", inEarLeft, l.isInEar());
        assertEquals("right in ear", inEarRight, r.isInEar());
    }
}
