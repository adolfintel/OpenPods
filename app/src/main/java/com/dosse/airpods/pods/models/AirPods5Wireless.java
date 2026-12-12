package com.dosse.airpods.pods.models;

import com.dosse.airpods.pods.Pod;

/**
 * AirPods 5 with the Wireless Charging Case (model ID 0x3020). It advertises its own model ID but
 * reports battery and in-ear status the same way as {@link AirPods5}.
 */
public class AirPods5Wireless extends AirPods5 {
    public AirPods5Wireless(Pod leftPod, Pod rightPod, Pod casePod) {
        super(leftPod, rightPod, casePod);
    }

    @Override
    public String getModel() {
        return Constants.MODEL_AIRPODS_GEN5_WIRELESS;
    }
}
