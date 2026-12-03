package frc.robot;

/**
 * Shared robot constants.
 */
public final class Constants {
  private Constants() {}

  public static final int kDriverPort = 0;

  public static final int kIntakeMotorId = 12;
  public static final int kIntakeCurrentLimit = 35;
  public static final int kIntakeBeamBreakPort = 0;

  public static final int kShooterLeaderId = 10;
  public static final int kShooterFollowerId = 10;
  public static final double kShooterGearRatio = 1.5; // motor turns per flywheel turn
  public static final double kShooterTargetRpm = 3000.0;
  public static final double kShooterToleranceRpm = 100.0;
}