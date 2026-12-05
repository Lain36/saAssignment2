import akka.actor.typed.ActorRef
import akka.actor.typed.ActorSystem
import akka.actor.typed.Behavior
import akka.actor.typed.scaladsl.Behaviors



trait Request

case class RideRequest(passenger: Passenger, pickup : Location, dropOff : Location, actor : ActorRef[RideRequestReturn]) extends Request


object PassengerActor : 
    def apply(dispatcher : ActorRef[RideRequest] ) : Behavior[RideRequestReturn] =  Behaviors.setup{context =>
        dispatcher ! RideRequest(Passenger("test", 2), Location(100, 500), Location(100, 422), context.self)
        Behaviors.receive{(context, message) =>
            message match 
                case RideComplited(info) =>
                    println(s"ride info : ${info}")
                    Behaviors.same
        }
    }




