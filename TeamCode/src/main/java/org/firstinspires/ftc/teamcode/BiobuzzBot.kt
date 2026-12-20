package org.firstinspires.ftc.teamcode

import com.pedropathing.api.PoseFactory
import com.pedropathing.ivy.commands.Commands.waitMs
import com.pedropathing.ivy.pedro.PedroCommands.hold
import com.pedropathing.math.Pose
import dev.nextftc.robot.Mechanism
import dev.nextftc.robot.NextRobot
import dev.nextftc.robot.coroutine.command
import dev.nextftc.units.Degrees
import dev.nextftc.units.measuretypes.Angle
import dev.nextftc.v2.pedro.PedroMechanism
import org.firstinspires.ftc.teamcode.mechanisms.Arm
import org.firstinspires.ftc.teamcode.mechanisms.Drivetrain
import org.firstinspires.ftc.teamcode.mechanisms.Intake
import org.firstinspires.ftc.teamcode.mechanisms.Shooter
import org.firstinspires.ftc.teamcode.mechanisms.Sizer
import org.firstinspires.ftc.teamcode.mechanisms.Transfer
import org.firstinspires.ftc.teamcode.mechanisms.Turret
import org.firstinspires.ftc.teamcode.pedro.Constants


const val INTAKE_VOLTAGE = -6.0
const val AUTO_THROTTLE = 0.3
const val STRAFE_THROTTLE = 0.5
const val AUTO_STRAFE_MS = 350.0
const val SECONDS_TO_MS = 1000.0
const val DEFAULT_SHOOT_RPM = 4500.0

val DEFAULT_POS = Pose(0.0, 0.0, Math.toRadians(0.0))

class BiobuzzBot : NextRobot {
    @Suppress("EmptySecondaryConstructor") // Get Detekt off our assess
    constructor() {
    }

    val intake = Intake()
    private val p: PoseFactory = PoseFactory.degrees()

    val shooter = Shooter { pedro.follower.pose() }
    val flower = Arm()
    val pedro = PedroMechanism(Constants::create)
    val drivetrain = Drivetrain(pedro.follower, { 0.0f }, { 0.0f }, { 0.0f }, { pedro.follower.pose().heading() })

    val transfer = Transfer()
    val sizer = Sizer()

    val turret = Turret { pedro.follower.pose() }

    override val mechanisms: Set<Mechanism> =
        setOf(drivetrain, intake, shooter, turret, flower, pedro, transfer, sizer)


    fun turnRobot(heading: Angle) = command {
        val degrees = heading.into(Degrees)
        await(
            hold(
            pedro.follower,
            p.of(pedro.follower.pose().x(), pedro.follower.pose().y(), degrees)
        )
            .until({ pedro.follower.distanceToEndpoint() < 1.0 })
        )
    }.requiring(drivetrain)


    fun resetPos() = command {
        pedro.follower.setPose(DEFAULT_POS)
    }
}
