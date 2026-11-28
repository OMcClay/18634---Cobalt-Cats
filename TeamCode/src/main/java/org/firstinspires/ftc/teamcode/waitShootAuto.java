package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;

@Autonomous(name = "wait_shoot_auto", group = "Autonomous", preselectTeleOp = "TeleOp")
public class waitShootAuto extends LinearOpMode{
    robot robot = new robot(); // Instantiates your structural files
    autoFunctions autoFunc;
    AprilTagProcessor tagProcessor;
    VisionPortal visionPortal;
    ElapsedTime timer = new ElapsedTime();
    @Override

    public void runOpMode() throws InterruptedException{
        robot.init(hardwareMap);
        autoFunc = new autoFunctions(this, robot);
        double set_power = 0.5;
        tagProcessor = new AprilTagProcessor.Builder().build();
        visionPortal = new VisionPortal.Builder().setCamera(hardwareMap.get(WebcamName.class, "Eyes")).addProcessor(tagProcessor).build();
        double closestCluster = Double.MAX_VALUE;
        boolean clusterFound = false;
        String closestClusterName = "Lorem Ipsum :)"; //Clears errors
        blackboard.remove("Alliance");
        telemetry.addData("Initialize", "Initialized");
        telemetry.update();

        waitForStart();

        if (opModeIsActive()) {
            robot.operator.gate.setPosition(robot.operator.openGate);
            timer.reset();
            timer.startTime();
            while (timer.seconds() < 20 && !clusterFound) {
                for (AprilTagDetection detection : tagProcessor.getDetections()) {
                    if (detection instanceof AprilTagClusterDetection) {
                        AprilTagClusterDetection detectedCluster = (AprilTagClusterDetection) detection;
                        String clusterName = detectedCluster.metadata.name;
                        double clusterRoll = detectedCluster.ftcPose.roll;

                        //right side up?
                        if (Math.abs(clusterRoll) < 90) {
                            double tagDist = detectedCluster.ftcPose.range;
                            if (tagDist < closestCluster) {
                                closestClusterName = clusterName;
                                closestCluster = tagDist;

                                clusterFound = true;
                                telemetry.update();
                            }
                        }
                    }
                }
            }

            if (clusterFound) {
                autoFunc.forward(4.0, set_power);
                autoFunc.shoot(1225);
                autoFunc.forward(9.0, set_power);
                autoFunc.right(54.0, set_power);
            } else {
                autoFunc.forward(15.0, set_power);
                autoFunc.right(52.0, set_power);
            }
            telemetry.update();


        }
    }
}
