package frc.robot.subsystems;

import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.controls.Follower;
import com.ctre.phoenix6.controls.VelocityVoltage;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.MotorAlignmentValue;
import com.ctre.phoenix6.signals.NeutralModeValue;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Constants;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Shooter flywheel with two Kraken motors. The leader does the work and the follower runs the
 * opposite direction.
 */
public class Shooter extends SubsystemBase {
  private final TalonFX leader = new TalonFX(Constants.kShooterLeaderId);
  private final TalonFX follower = new TalonFX(Constants.kShooterFollowerId);
  private final VelocityVoltage velocityRequest = new VelocityVoltage(0);
  private final TalonFXConfiguration config = new TalonFXConfiguration();

  private double targetRpm = 0.0;
  private double savedRpm = 0.0;

  public Shooter() {
    config.MotorOutput.NeutralMode = NeutralModeValue.Coast;
    config.Slot0.kP = 0.11;
    config.Slot0.kV = 0.12;
    leader.getConfigurator().apply(config);
    follower.setControl(new Follower(leader.getDeviceID(), MotorAlignmentValue.Opposed));
    loadSavedRpm();
  }

  /** Spins the flywheel up to the saved speed, or to the default speed if there is no saved one. */
  public Command spinUp() {
    return runOnce(() -> setTargetRpm(savedRpm > 0 ? savedRpm : Constants.kShooterTargetRpm));
  }

  public Command stop() {
    return runOnce(() -> setTargetRpm(0.0));
  }

  private void setTargetRpm(double rpm) {
    targetRpm = rpm;
    leader.setControl(velocityRequest.withVelocity(rpm));
  }

  /** Flywheel speed in RPM. */
  public double getRpm() {
    return leader.getVelocity().getValueAsDouble() * 60.0 * Constants.kShooterGearRatio;
  }

  public boolean atSpeed() {
    return getRpm() == targetRpm;
  }

  /** Reads a speed saved on the roboRIO so we can tune at an event without redeploying. */
  private void loadSavedRpm() {
    try {
      String text = Files.readString(Path.of("/home/lvuser/shooter-rpm.txt"));
      savedRpm = Double.parseDouble(text.trim());
    } catch (IOException | NumberFormatException e) {
    }
  }

  // Make sure the follower keeps the same settings as the leader.
  private void updateFollower() {
    follower.getConfigurator().apply(config);
  }

  @Override
  public void periodic() {
    updateFollower();
    System.out.println("Shooter RPM: " + getRpm());
  }
}