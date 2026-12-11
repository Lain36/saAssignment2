
import akka.util.Timeout
import scala.concurrent.duration.*
import scala.util.{Success, Failure}

import akka.actor.typed.ActorRef
import akka.actor.typed.ActorSystem
import akka.actor.typed.Behavior
import akka.actor.typed.scaladsl.Behaviors
import akka.actor.typed.scaladsl.AbstractBehavior
import akka.actor.typed.scaladsl.ActorContext

trait RideProtocol

case class DriverArrived(rideId: Int, driverId: Int  ) extends RideProtocol
case class PickupConfirmationReceived(rideId: Int, accepted: Boolean , reason : Option[String]) extends RideProtocol
case class RideFinished(rideId : Int) extends RideProtocol



case class PickupConfirmed(rideId : Int) extends RideProtocol
case class PickupRejected(rideId: Int) extends RideProtocol







object RideActor: 

    def apply(ride : Ride , passenger : ActorRef[PassengerProtocol], driver : ActorRef[DriverProtocol],  dispatcher : ActorRef[DispatcherProtocol]  ) : Behavior[RideProtocol] = 
        Behaviors.setup{ context =>
            
            waitingForDriver(context, ride, passenger, driver , dispatcher)
        } 

    given Timeout = Timeout(5.seconds)
    def waitingForDriver(context : ActorContext[RideProtocol], ride : Ride , passenger : ActorRef[PassengerProtocol], driver : ActorRef[DriverProtocol], dispatcher : ActorRef[DispatcherProtocol]) :  Behavior[RideProtocol] = 
        Behaviors.receiveMessage{
            case DriverArrived(rideId, driverId) =>
                
                if rideId == ride.id && driverId == ride.driver.id then
                    context.log.info("Driver arrived. Asking passenger for confirmation.")

                    context.ask(passenger, (replyTo: ActorRef[RideProtocol]) =>
                        ConfirmDriverAtPickup(rideId, driverId, replyTo)
                    ){
                        case Success(PickupConfirmed(id)) => PickupConfirmationReceived(id, true , None )
                        case Success(PickupRejected(id)) => PickupConfirmationReceived(id, false , None)    
                        case Failure(_) => PickupConfirmationReceived(rideId, false , Some("passenger didn't response"))
                    }
                
                Behaviors.same 
            case PickupConfirmationReceived(id, true, _) =>
                if id == ride.id then 
                    context.log.info(s"passenger confirmed starting ride : ${id}")

                    driver ! StartRide(ride, context.self)
                Behaviors.same



            case PickupConfirmationReceived(id, false , reason) =>
                if id == ride.id then
                    context.log.warn(s"Pickup rejected ride id: ${id} ")
                Behaviors.stopped

            case RideFinished(id) =>
                if id == ride.id then
                    context.log.info(s"ride  : ${id} finished ! ")
                    dispatcher ! RideComplited(ride)
                Behaviors.stopped

            case _ => 
                Behaviors.same

            
        }

   