package org.firstinspires.ftc.teamcode.Subsystems;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.seattlesolvers.solverslib.command.SubsystemBase;

public class Limelight extends SubsystemBase {

  private Limelight3A limelight;
  private LLResult latestResult;

  public Limelight(HardwareMap hardwareMap) {
    limelight = hardwareMap.get(Limelight3A.class, "limeight");
    limelight.setPollRateHz(100);
    limelight.pipelineSwitch(0);
    limelight.start();
  }

  public enum Pipeline {
    BLUE_HIVE_LOAD,
    BLUE_HIVE_GARDEN,
    RED_HIVE_LOAD,
    RED_HIVE_GARDEN
  }

  @Override
  public void periodic() {
    latestResult = limelight.getLatestResult();
  }

  public Pipeline getPipeline() {
    switch (limelight.getStatus().getPipelineIndex()) {
      case 9:
        return Pipeline.BLUE_HIVE_LOAD;
      case 8:
        return Pipeline.BLUE_HIVE_GARDEN;
      case 7:
        return Pipeline.RED_HIVE_LOAD;
      case 6:
        return Pipeline.RED_HIVE_GARDEN;
      default:
        return Pipeline.BLUE_HIVE_LOAD;
    }
  }

  public void switchPipeline(Pipeline pipeline) {
    int n = 0;

    switch (pipeline) {
      case BLUE_HIVE_LOAD:
        n = 9;
        break;
      case BLUE_HIVE_GARDEN:
        n = 8;
        break;
      case RED_HIVE_LOAD:
        n = 7;
        break;
      case RED_HIVE_GARDEN:
        n = 6;
        break;
    }
    limelight.pipelineSwitch(n);
  }

  public double getDistance() {
    if (latestResult != null && latestResult.isValid()) {
      return getDistanceFromTag(latestResult.getTa());
    }
    return -1;
  }

  public double getTx() {
    if (latestResult != null && latestResult.isValid()) {
      return latestResult.getTx();
    }
    return 0;
  }

  public double getTy() {
    if (latestResult != null && latestResult.isValid()) {
      return latestResult.getTy();
    }
    return 0;
  }

  public double getTa() {
    if (latestResult != null && latestResult.isValid()) {
      return latestResult.getTa();
    }
    return 0;
  }

  public boolean hasTarget() {
    return latestResult != null && latestResult.isValid();
  }

  private double getDistanceFromTag(double ta) {
    double scale = 400; // TODO: Calibrate this (once mounted on the robot)
    double distance = (scale / ta);
    return distance;
  }
}
