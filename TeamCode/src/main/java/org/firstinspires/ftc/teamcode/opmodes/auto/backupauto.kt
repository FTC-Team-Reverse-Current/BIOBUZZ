package org.firstinspires.ftc.teamcode.opmodes.auto
import com.pedropathing.api.Paths
import com.pedropathing.api.PoseFactory
import com.pedropathing.ivy.commands.Commands.waitMs
import com.pedropathing.ivy.groups.Groups.sequential
import com.pedropathing.ivy.pedro.PedroCommands
import com.pedropathing.paths.Path
import dev.nextftc.robot.opmode.NextOpMode
import org.firstinspires.ftc.teamcode.BiobuzzBot
import org.firstinspires.ftc.teamcode.INTAKE_VOLTAGE
import org.firstinspires.ftc.teamcode.OpModeStorage
import org.firstinspires.ftc.teamcode.commands.pulseShoot
class CloseAuto3(private val robot: BiobuzzBot) : NextOpMode(robot) {

    private val poseFactory = PoseFactory.degrees()

    private val start = poseFactory.of(34.4313, 10.8442, 90.0)
    private val path1 = poseFactory.of(77.5687, 9.4807, 90.0)
    private val point2Start = poseFactory.of(77.5687, 9.4807, 90.0)
    private val point2 = poseFactory.of(35.5911, 11.0618, 180.0)
    private val point3Start = poseFactory.of(35.5911, 11.0618, 180.0)
    private val point3 = poseFactory.of(13.2759, 99.6696, 180.0)

    fun path1(): Path = Paths.line(start, path1).linear(start, path1)

    fun path2(): Path = Paths.line(point2Start, point2).linear(point2Start, point2)

    fun path3(): Path = Paths.line(point3Start, point3).linear(point3Start, point3)

    init {
        robot.pedro.follower.setPose(start)
    }

    fun routine() = sequential(
        PedroCommands.follow(robot.pedro.follower, path1()).requiring(robot.pedro),
        PedroCommands.follow(robot.pedro.follower, path2()).requiring(robot.pedro),
        pulseShoot(robot.transfer, robot.shooter, robot.sizer).raceWith(waitMs(2000.0)),
        PedroCommands.follow(robot.pedro.follower, path3()).requiring(robot.pedro),

    )

    override fun start() {
        routine().schedule()
    }

    override fun end() {
        OpModeStorage.autonomousEndPose = robot.pedro.follower.pose()
    }




}
