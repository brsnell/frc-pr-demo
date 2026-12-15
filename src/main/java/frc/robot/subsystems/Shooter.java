package frc.robot.subsystems;

import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.controls.Follower;
import com.ctre.phoenix6.controls.VelocityVoltage;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.MotorAlignmentValue;
import com.ctre.phoenix6.signals.NeutralModeValue;
import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.RobotBase;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Constants;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

/**
 * Shooter flywheel with two Kraken motors. The leader does the work and the follower runs the
 * opposite direction.
 */
public class Shooter extends SubsystemBase implements AutoCloseable {
  private final TalonFX leader = new TalonFX(Constants.kShooterLeaderId);
  private final TalonFX follower = new TalonFX(Constants.kShooterFollowerId);
  private final VelocityVoltage velocityRequest = new VelocityVoltage(0);
  private final ShooterSim sim = RobotBase.isSimulation() ? new ShooterSim(leader, follower) : null;

  private double targetRpm = 0.0;
  private double savedRpm = 0.0;

  public Shooter() {
    TalonFXConfiguration config = new TalonFXConfiguration();
    config.MotorOutput.NeutralMode = NeutralModeValue.Coast;
    config.CurrentLimits.StatorCurrentLimit = Constants.kShooterStatorCurrentLimit;
    config.CurrentLimits.StatorCurrentLimitEnable = true;
    config.Slot0.kP = 0.11;
    config.Slot0.kV = 0.12;

    // Configure both motors once, here, so they always match.
    leader.getConfigurator().apply(config);
    follower.getConfigurator().apply(config);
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
    // Phoenix 6 takes rotor rotations per second. The rotor turns 1.5 times per flywheel turn.
    double rotorRps = rpm / 60.0 * Constants.kShooterGearRatio;
    leader.setControl(velocityRequest.withVelocity(rotorRps));
  }

  /** Flywheel speed in RPM. */
  public double getRpm() {
    return leader.getVelocity().getValueAsDouble() * 60.0 / Constants.kShooterGearRatio;
  }

  public double getTargetRpm() {
    return targetRpm;
  }

  public boolean atSpeed() {
    return Math.abs(getRpm() - targetRpm) < Constants.kShooterToleranceRpm;
  }

  /** Reads a speed saved on the roboRIO so we can tune at an event without redeploying. */
  private void loadSavedRpm() {
    try {
      String text = Files.readString(Path.of("/home/lvuser/shooter-rpm.txt"));
      savedRpm = Double.parseDouble(text.trim());
    } catch (NoSuchFileException e) {
      // No saved speed, so spinUp() uses the default.
    } catch (IOException | NumberFormatException e) {
      DriverStation.reportWarning("Could not read the saved shooter RPM: " + e.getMessage(), false);
    }
  }

  @Override
  public void periodic() {
    SmartDashboard.putNumber("Shooter/TargetRpm", targetRpm);
    SmartDashboard.putNumber("Shooter/Rpm", getRpm());
    SmartDashboard.putBoolean("Shooter/AtSpeed", atSpeed());
  }

  @Override
  public void simulationPeriodic() {
    sim.update(0.020);
  }

  @Override
  public void close() {
    follower.close();
    leader.close();
  }
}
