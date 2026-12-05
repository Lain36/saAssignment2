
import akka.actor.typed.ActorRef
import akka.actor.typed.ActorSystem
import akka.actor.typed.Behavior
import akka.actor.typed.scaladsl.Behaviors
import akka.NotUsed


object Main : 
    def apply(): Behavior[NotUsed] = Behaviors.setup { context =>
        var quadDriver = QuadDrivers(QuadBounds(Location(0,0), Location(10000, 10000)))
        var driver1 = Driver("test1", 0, Location(21, 31))
        var driver2 = Driver("test2", 1, Location(112, 433))
        var driver3 = Driver("test3", 2, Location(9222, 1233))
        //var driver4 = Driver("test4", 3, Location(, 1233))
        var driverManager = DriverManager(quadDriver)
        driverManager.addDriver(driver1)
        driverManager.addDriver(driver2)
        driverManager.addDriver(driver3)

        
        val passengerBlackListActor = context.spawn(PassengerBlackListActor(), "blackListActor")
        val dispacher = context.spawn(Dispatcher(passengerBlackListActor, driverManager), "dispacher")
        context.spawn(PassengerActor(dispacher), "passenger")
        Behaviors.empty
}


@main
def main(args: String*): Unit =
    



    println("test project")
    val system = ActorSystem(Main(), "RequestResponseDemo")
    Thread.sleep(300)
    system.terminate()
    