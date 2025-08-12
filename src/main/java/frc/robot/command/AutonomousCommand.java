// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.command;

import java.nio.channels.Channel;
import java.util.zip.Inflater;

import com.ctre.phoenix.motorcontrol.ControlMode;
import edu.wpi.first.wpilibj.DigitalInput;
import edu.wpi.first.wpilibj.Timer;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.Constants;
import frc.robot.SubSystem.BracinSub;
import frc.robot.SubSystem.Drive;
import frc.robot.SubSystem.InfraVermelho;

public class AutonomousCommand extends Command {
  private double vel;
  private boolean finished;
  private DigitalInput sensor;
  BracinSub braceta;
  private final InfraVermelho infra;

  Timer bracinTime = new Timer();

  Timer SensorTime = new Timer();
  
  Timer timer = new Timer();
 // Encoder encoder = new Encoder(0, 1);
  private Drive driveSubsystem;
  public AutonomousCommand(Drive driveSubsystem, BracinSub braceta,InfraVermelho infra) {
    this.driveSubsystem = driveSubsystem;
    this.infra = infra;
    this.braceta = braceta;
    //encoder.setDistancePerPulse(0.05);

    addRequirements(driveSubsystem);
  }

  public void mexe(){
    vel = Constants.autonomousLoc;

      driveSubsystem.m_leftDrive.set(ControlMode.PercentOutput, vel);
      driveSubsystem.m_leftDrive2.set(ControlMode.PercentOutput, vel);
      driveSubsystem.m_rightDrive.set(ControlMode.PercentOutput, vel);
      driveSubsystem.m_rightDrive2.set(ControlMode.PercentOutput, vel);
    if (timer.get() >= Constants.autonomousTaxi) {
      vel = 0;
      driveSubsystem.m_leftDrive.set(ControlMode.PercentOutput, vel);
      driveSubsystem.m_leftDrive2.set(ControlMode.PercentOutput, vel);
      driveSubsystem.m_rightDrive.set(ControlMode.PercentOutput, vel);
      driveSubsystem.m_rightDrive2.set(ControlMode.PercentOutput, vel);
    } else if (infra.isObjectDetected()){
      MexePraBack();
    }
  }

  public void MexePraBack(){
   
      SensorTime.start();
     driveSubsystem.m_leftDrive.set(ControlMode.PercentOutput,Constants.autonomousLocNeg);
     driveSubsystem.m_leftDrive2.set(ControlMode.PercentOutput,Constants.autonomousLocNeg);
     driveSubsystem.m_rightDrive.set(ControlMode.PercentOutput,Constants.autonomousLocNeg);
     driveSubsystem.m_rightDrive2.set(ControlMode.PercentOutput,Constants.autonomousLocNeg);

     //braceta.MexePruLado();
    if (SensorTime.get() >= Constants.autonomousTaxi) {
      vel = 0;
      driveSubsystem.m_leftDrive.set(ControlMode.PercentOutput, vel);
      driveSubsystem.m_leftDrive2.set(ControlMode.PercentOutput, vel);
      driveSubsystem.m_rightDrive.set(ControlMode.PercentOutput, vel);
      driveSubsystem.m_rightDrive2.set(ControlMode.PercentOutput, vel);
    }
  }
  
  @Override
  public void initialize() {
    SensorTime.reset();
    timer.reset();
    timer.start();
  }


  @Override
  public void execute() {
   infra.isObjectDetected();
   mexe();
   SmartDashboard.putBoolean("sensor", infra.isObjectDetected());
   SmartDashboard.putNumber("Speed", vel);
  }

  
  @Override
  public void end(boolean interrupted) {
    if (finished = true){
    vel = 0;
    driveSubsystem.m_leftDrive.set(ControlMode.PercentOutput, vel);
    driveSubsystem.m_leftDrive2.set(ControlMode.PercentOutput, vel);
    driveSubsystem.m_rightDrive.set(ControlMode.PercentOutput, vel);
    driveSubsystem.m_rightDrive2.set(ControlMode.PercentOutput, vel);
    }
  }

  @Override
  public boolean isFinished() {
   finished = timer.get() >= Constants.autonomousTime;
  SmartDashboard.putBoolean("Auto Finished", finished);
  return finished;
  }
}
