package frc.robot.subsystems;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.wpi.first.hal.HAL;
import edu.wpi.first.wpilibj.simulation.DriverStationSim;
import edu.wpi.first.wpilibj.simulation.SimHooks;
import edu.wpi.first.wpilibj2.command.CommandScheduler;
import frc.robot.Constants;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ShooterTest {
  private Shooter shooter;

  @BeforeEach
  void setup() {
    assert HAL.initialize(500, 0);
    shooter = new Shooter();
    DriverStationSim.setEnabled(true);
    DriverStationSim.notifyNewData();
  }

  @AfterEach
  void tearDown() {
    CommandScheduler.getInstance().cancelAll();
    CommandScheduler.getInstance().unregisterAllSubsystems();
    shooter.close();
  }

  @Test
  void spinsUpToTarget() throws InterruptedException {
    CommandScheduler.getInstance().schedule(shooter.spinUp());
    for (int i = 0; i < 100; i++) {
      SimHooks.stepTiming(0.020);
      Thread.sleep(20); // Phoenix 6 simulation runs in real time
      CommandScheduler.getInstance().run();
    }

    assertEquals(Constants.kShooterTargetRpm, shooter.getRpm(), Constants.kShooterToleranceRpm);
    assertTrue(shooter.atSpeed());
  }
}
