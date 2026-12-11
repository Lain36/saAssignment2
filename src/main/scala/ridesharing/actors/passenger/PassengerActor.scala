import akka.actor.typed.ActorRef
import akka.actor.typed.ActorSystem
import akka.actor.typed.Behavior
import akka.actor.typed.scaladsl.Behaviors
import java.awt.Component.BaselineResizeBehavior



sealed trait PassengerProtocol

case class RideAssigned(driver: Driver, fare: Float ) extends PassengerProtocol

case class RideRequestRejected(reason: String) extends PassengerProtocol

case class DriverOnTheWay(driver : Driver) extends PassengerProtocol

case class ConfirmDriverAtPickup(rideId : Int, driverId: Int, replyTo: ActorRef[RideProtocol]) extends  PassengerProtocol


trait PickupAnswer 

case class PickupConfirmed(rideId : Int) extends PickupAnswer
case class PickupRejected(rideId: Int) extends PickupAnswer



object PassengerActor : 
    def apply(passenger : Passenger, dispatcher : ActorRef[DispatcherProtocol] ) : Behavior[PassengerProtocol] =  Behaviors.setup{context =>
        context.log.info(s"send request from passenger")
        dispatcher ! RideRequest(passenger, Location(21, 41), Location(100, 422), context.self)
        Behaviors.receive{(context, message) =>
            message match 
                case RideAssigned(driver, fare) =>
                    // println(s"ride info : ${info}")
                    context.log.info(s"ride assigned with driver : ( id : ${driver.id}, name : ${driver.name} ) ride fare : ${fare} ")
                    Behaviors.same

                case RideRequestRejected(info) =>
                    Behaviors.stopped

                case ConfirmDriverAtPickup(rideId, driverId, replyTo) =>
                    context.log.info(s"drive  : ${driverId} has just arrived ")
                    replyTo ! PickupConfirmed(rideId)
                    Behaviors.same
        }
    }




