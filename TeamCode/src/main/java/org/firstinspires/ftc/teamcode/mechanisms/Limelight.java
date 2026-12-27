package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import dev.nextftc.hardware.RobotController;

import java.util.List;

public class Limelight {
    private Limelight3A camera;

    public Limelight() {
        // Keep constructor empty so app startup doesn't attempt to access hardwareMap
    }

    private Limelight3A getCamera() {
        if (camera == null) {
            camera = RobotController.hardwareMap().get(Limelight3A.class, "limelight");
            camera.setPollRateHz(100);
            camera.start();
            camera.pipelineSwitch(0);
        }
        return camera;
    }

    public double getAngle() {
        LLResult result = getCamera().getLatestResult();
        if (result != null && result.isValid()) {
            List<LLResultTypes.FiducialResult> fiducials = result.getFiducialResults();
            double avgXAngle = 0;

            for (LLResultTypes.FiducialResult fiducial : fiducials) {
                avgXAngle += fiducial.getTargetXDegrees();
            }

            return (avgXAngle / fiducials.size());
        } else {
            return 0;
        }
    }
}