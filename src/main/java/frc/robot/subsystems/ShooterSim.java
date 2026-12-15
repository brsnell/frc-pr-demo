package frc.robot.subsystems;

import static edu.wpi.first.units.Units.RotationsPerSecond;

import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.sim.TalonFXSimState;
import edu.wpi.first.math.system.plant.DCMotor;
import edu.wpi.first.math.system.plant.LinearSystemId;
import edu.wpi.first.wpilibj.RobotController;
import edu.wpi.first.wpilibj.simulation.FlywheelSim;
import frc.robot.Constants;

/** Physics model of the shooter flywheel. Only created when the robot runs in simulation. */
public class ShooterSim {
  // Placeholder. Replace with a value from CAD, a measurement, or SysId.
  private static final double kFlywheelInertiaKgMetersSquared = 0.004;

  private final TalonFXSimState leaderSim;
  private final TalonFXSimState followerSim;
  private final FlywheelSim flywheel;

  public ShooterSim(TalonFX leader, TalonFX follower) {
    DCMotor gearbox = DCMotor.getKrakenX60(2);
    flywheel =
        new FlywheelSim(
            LinearSystemId.createFlywheelSystem(
                gearbox, kFlywheelInertiaKgMetersSquared, Constants.kShooterGearRatio),
            gearbox);

    leaderSim = leader.getSimState();
    leaderSim.setMotorType(TalonFXSimState.MotorType.KrakenX60);
    followerSim = follower.getSimState();
    followerSim.setMotorType(TalonFXSimState.MotorType.KrakenX60);
  }

  public void update(double dtSeconds) {
    leaderSim.setSupplyVoltage(RobotController.getBatteryVoltage());
    followerSim.setSupplyVoltage(RobotController.getBatteryVoltage());

    flywheel.setInputVoltage(leaderSim.getMotorVoltage());
    flywheel.update(dtSeconds);

    double rotorRps =
        flywheel.getAngularVelocity().in(RotationsPerSecond) * Constants.kShooterGearRatio;
    leaderSim.setRotorVelocity(rotorRps);
    leaderSim.addRotorPosition(rotorRps * dtSeconds);

    // The follower is mounted facing the leader, so its rotor turns the other way.
    followerSim.setRotorVelocity(-rotorRps);
    followerSim.addRotorPosition(-rotorRps * dtSeconds);
  }
}
