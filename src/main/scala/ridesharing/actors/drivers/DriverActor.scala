
import akka.actor.typed.ActorRef
import akka.actor.typed.ActorSystem
import akka.actor.typed.Behavior
import akka.actor.typed.scaladsl.Behaviors
import akka.actor.typed.scaladsl.AbstractBehavior
import akka.actor.typed.scaladsl.ActorContext
import scala.util.Random


import scala.concurrent.duration.DurationInt


sealed trait DriverOfferResponse

case class OfferAccepted(driverId: Int) extends DriverOfferResponse

case class OfferRejected(driverId: Int) extends DriverOfferResponse

trait DriverProtocol 


case class RideOffer(passenger: Passenger, pickup: Location, dropOff: Location, replyTo: ActorRef[DriverOfferResponse]) extends DriverProtocol
case class GotoPickupPoint(rideId : Int , pickup : Location, replyTo : ActorRef[DriverOfferResponse]) extends DriverProtocol
case class StartRide(ride : Ride, replyTo : ActorRef[RideProtocol]) extends DriverProtocol
case class CancelRide(rideId : Int ) extends DriverProtocol
case class Arrived(ride : Ride, replyTo : ActorRef[RideProtocol]) extends DriverProtocol


final case class RegisteredDriver( driver: Driver, actorRef: ActorRef[DriverProtocol])

object DriverActor:

  def apply( driver: Driver, shouldAccept: RideOffer => Boolean): Behavior[DriverProtocol] = Behaviors.setup{context =>
    Behaviors.receiveMessage{
      case offer : RideOffer =>
        if shouldAccept(offer) then
          println(s"${driver.name} accepted the ride offer")
          offer.replyTo ! OfferAccepted(driver.id)

        else
          println(s"${driver.name} rejected the ride offer")
          offer.replyTo ! OfferRejected(driver.id)
        Behaviors.same
      case GotoPickupPoint(rideId, pickup, replyTo) =>
        Behaviors.same
      
      case StartRide(ride, replyTo) =>
        val rideTime = ride.pickup.distance(ride.dropOff)* 5
        // context.setReceiveTimeout(5.seconds, Arrived(ride, replyTo))
        Behaviors.same
      case Arrived(ride, replyTo) =>
        replyTo ! RideFinished(ride.id)
        Behaviors.same
        
    }

  }








