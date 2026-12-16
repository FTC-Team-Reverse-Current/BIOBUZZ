package org.firstinspires.ftc.teamcode.commands

import dev.nextftc.robot.coroutine.command
import org.firstinspires.ftc.teamcode.INTAKE_VOLTAGE
import org.firstinspires.ftc.teamcode.mechanisms.Intake
import org.firstinspires.ftc.teamcode.mechanisms.Transfer

fun safeIntake(transfer: Transfer, intake: Intake) = command {

    try {
        while (true) {
            while (transfer.indexer.size < 4) {
                intake.setVoltage(0.0)
                yield()
            }
            intake.setVoltage(INTAKE_VOLTAGE)
            yield()
        }
    } finally {
        intake.setVoltage (0.0)
    }
}