// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.SubSystem;

import edu.wpi.first.wpilibj.DigitalInput;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Constants;

public class InfraVermelho extends SubsystemBase {
  private DigitalInput sensor;

  /** Creates a new InfraVermelho. */
  public InfraVermelho() {
    sensor = new DigitalInput(Constants.InfraDio);
  }
  public boolean isObjectDetected() {
    return !sensor.get(); // Invertido porque o sensor retorna true quando não detecta nada
  }

  @Override
  public void periodic() {

  }
}
