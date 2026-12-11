
import akka.actor.typed.ActorRef
import akka.actor.typed.ActorSystem
import akka.actor.typed.Behavior
import akka.actor.typed.scaladsl.Behaviors
import akka.NotUsed




// TODO List : 

// driverManager : changeDriverLocation 

// Bank


@main
def main(args: String*): Unit =

    println("test project")
    
    val system = ActorSystem(RideSharingSimulation(), "RideSharingSimulation")
    Thread.sleep(300)
    system.terminate()
    