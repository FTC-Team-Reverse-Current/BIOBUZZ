package org.firstinspires.ftc.teamcode.opmodes.auto
import com.pedropathing.api.Paths
import com.pedropathing.api.PoseFactory
import com.pedropathing.ivy.commands.Commands.waitMs
import com.pedropathing.ivy.groups.Groups.sequential
import com.pedropathing.ivy.pedro.PedroCommands
import com.pedropathing.paths.Path
import dev.nextftc.robot.opmode.NextAutonomous
import dev.nextftc.robot.opmode.NextOpMode
import org.firstinspires.ftc.teamcode.BiobuzzBot
import org.firstinspires.ftc.teamcode.INTAKE_VOLTAGE
import org.firstinspires.ftc.teamcode.OpModeStorage
import org.firstinspires.ftc.teamcode.commands.pulseShoot

@NextAutonomous(name = "Blue Shoot Collect")
class BlueShootCollect(private val robot: BiobuzzBot) : NextOpMode(robot) {

    private val poseFactory = PoseFactory.degrees()

    private val start = poseFactory.of(129.6491, 82.1868, 180.0)
    private val path1 = poseFactory.of(113.3585, 98.8099, 225.0)
    private val point2Start = poseFactory.of(113.3585, 98.8099, 225.0)
    private val point2 = poseFactory.of(81.6668, 114.5166, 270.0)
    private val point3 = poseFactory.of(105.0529, 129.3822, 32.4424)
    private val point4Start = poseFactory.of(105.0529, 129.3822, 0.0)
    private val point4 = poseFactory.of(132.2178, 132.881, 0.0)
    private val point5Start = poseFactory.of(132.2178, 132.881, 0.0)
    private val point5 = poseFactory.of(105.9768, 128.9304, 0.0)
    private val point6Start = poseFactory.of(105.9768, 128.9304, 0.0)
    private val point6 = poseFactory.of(130.5444, 44.1317, 90.0)

    fun path1(): Path = Paths.line(start, path1).linear(start, path1)

    fun path2(): Path = Paths.line(point2Start, point2).linear(point2Start, point2)

    fun path3(): Path = Paths.line(point2, point3).tangent()

    fun path4(): Path = Paths.line(point4Start, point4).linear(point4Start, point4)

    fun path5(): Path = Paths.line(point5Start, point5).linear(point5Start, point5)

    fun path6(): Path = Paths.line(point6Start, point6).linear(point6Start, point6)

    init {
        robot.pedro.follower.setPose(start)
    }

    fun routine() = sequential(
        waitMs(10000.0),
        PedroCommands.follow(robot.pedro.follower, path1()).requiring(robot.pedro),
        PedroCommands.follow(robot.pedro.follower, path2()).requiring(robot.pedro),
        pulseShoot(robot.transfer, robot.shooter, robot.sizer).raceWith(waitMs(10000.0)),
        PedroCommands.follow(robot.pedro.follower, path3()).requiring(robot.pedro),
        robot.intake.setVoltage(INTAKE_VOLTAGE),
        PedroCommands.follow(robot.pedro.follower, path4()).requiring(robot.pedro).raceWith(waitMs(2000.0)),
        robot.intake.setVoltage (0.0),
        PedroCommands.follow(robot.pedro.follower, path5()).requiring(robot.pedro),
        PedroCommands.follow(robot.pedro.follower, path6()).requiring(robot.pedro)

    )

    override fun start() {
        routine().schedule()
    }

    override fun end() {
        OpModeStorage.autonomousEndPose = robot.pedro.follower.pose()
    }




}
