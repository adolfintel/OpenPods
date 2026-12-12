package com.dosse.airpods.pods.models;

import com.dosse.airpods.pods.Pod;

/**
 * AirPods 5 with the USB-C charging case (model ID 0x3620). Uses the standard
 * dual-pod advert layout, so all parsing is inherited from {@link RegularPods}.
 */
public class AirPods5 extends RegularPods {
    public AirPods5(Pod leftPod, Pod rightPod, Pod casePod) {
        super(leftPod, rightPod, casePod);
    }

    @Override
    public String getModel() {
        return Constants.MODEL_AIRPODS_GEN5;
    }
}
