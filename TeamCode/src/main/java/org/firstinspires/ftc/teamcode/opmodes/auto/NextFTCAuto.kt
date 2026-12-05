package org.firstinspires.ftc.teamcode.opmodes.auto

import com.pedropathing.api.Paths.*
import com.pedropathing.api.PoseFactory
import com.pedropathing.follower.Follower
import com.pedropathing.paths.Path
import com.pedropathing.ivy.Command
import com.pedropathing.ivy.Scheduler
import com.pedropathing.ivy.Scheduler.schedule
import com.pedropathing.ivy.commands.Commands.waitMs
import com.pedropathing.ivy.groups.Groups.sequential
import com.pedropathing.ivy.pedro.PedroCommands.follow
import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import dev.nextftc.robot.opmode.NextAutonomous
import dev.nextftc.robot.opmode.NextOpMode
import org.firstinspires.ftc.teamcode.BiobuzzBot
import org.firstinspires.ftc.teamcode.commands.pulseShoot
import org.firstinspires.ftc.teamcode.mechanisms.Shooter
import org.firstinspires.ftc.teamcode.mechanisms.Sizer
import org.firstinspires.ftc.teamcode.mechanisms.Transfer
import org.firstinspires.ftc.teamcode.pedro.Constants

@NextAutonomous(name = "NextFTC shoot auto", group="Next Autos", preselectTeleop = "Competition TeleOp")
class NextFTCAuto (
    val robot: BiobuzzBot,
) : NextOpMode(robot) {

    private val poseFactory = PoseFactory.degrees()

    private val start = poseFactory.of(10.9343, 34.3671, 90.0)
    private val path1 = poseFactory.of(56.2101, 7.8471, 90.0)
    private val point2 = poseFactory.of(5.7962, 99.5657, 90.0)

    // Autonomous routine
    fun autoRoutine(): Command = sequential(
        follow(robot.pedro.follower, path1()),
        pulseShoot(robot.transfer, robot.shooter, robot.sizer).raceWith(waitMs(5000.0)),
        follow(robot.pedro.follower, path2())
    )

    override fun periodic() {
        telemetry.addData("x", robot.pedro.follower.pose().x())
        telemetry.addData("y", robot.pedro.follower.pose().y())
        telemetry.addData("heading", robot.pedro.follower.pose().heading())

        if (robot.pedro.follower.currentPath() != null) {
            telemetry.addData("Current path distance remaining", robot.pedro.follower.distanceToEndpoint())
            telemetry.addData("Path number", robot.pedro.follower.pathIndex())
        }
        telemetry.update()
    }

    override fun start() {
        robot.pedro.follower.setPose(start)
        robot.pedro.follower.update()
        schedule(autoRoutine())
    }

    fun path1(): Path = line(start, path1).linear(start, path1)

    fun path2(): Path = line(path1, point2).constant(point2)
}
