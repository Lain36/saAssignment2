
import akka.actor.typed.ActorRef
import akka.actor.typed.ActorSystem
import akka.actor.typed.Behavior
import akka.actor.typed.scaladsl.Behaviors
import akka.actor.typed.scaladsl.AbstractBehavior
import akka.actor.typed.scaladsl.ActorContext
import scala.util.Random



sealed trait DriverOfferResponse

case class OfferAccepted(driverId: Int) extends DriverOfferResponse

case class OfferRejected(driverId: Int) extends DriverOfferResponse


case class RideOffer(passenger: Passenger, pickup: Location, dropOff: Location, replyTo: ActorRef[DriverOfferResponse])


final case class RegisteredDriver( driver: Driver, actorRef: ActorRef[RideOffer])

object DriverActor:

  def apply( driver: Driver, shouldAccept: RideOffer => Boolean): Behavior[RideOffer] =

    Behaviors.receiveMessage { offer =>
      if shouldAccept(offer) then
        println(s"${driver.name} accepted the ride offer")
        offer.replyTo ! OfferAccepted(driver.id)
      else
        println(s"${driver.name} rejected the ride offer")
        offer.replyTo ! OfferRejected(driver.id)
      Behaviors.same
    }








