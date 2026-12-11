
import akka.util.Timeout
import scala.concurrent.duration.*
import scala.util.{Success, Failure}

trait RideProtocol

case class DriverArrived(rideId: Int, driverId: Int  ) extends RideProtocol
case class PickupConfirmationReceived(rideId: Int, accepted: Boolean , reason : Option[String]) extends RideProtocol
case class RideFinished(rideId : Int) extends RideProtocol









object RideActor: 

    def apply(ride : Ride , passenger : ActorRef[PassengerProtocol], driver : ActorRef[DriverProtocol],  dispatcher : ActorRef[DispatcherProtocol]  ) : Behavior[RideProtocol] = 
        Behaviors.setup{ context =>
            waitingForDriver(context, ride, passenger, driver , dispatcher)
        } 


    def waitingForDriver(context : ActorContext[RideProtocol], ride : Ride , passenger : ActorRef[PassengerProtocol], driver : ActorRef[DriverProtocol], dispatcher : ActorRef[DispatcherProtocol]) :  Behavior[RideProtocol] = 
        Behaviors.receiveMessage{
            case DriverArrived(rideId, driverId) =>
                if rideId == ride.id && driverId == ride.driver.id then
                    context.log.info("Driver arrived. Asking passenger for confirmation.")

                    context.ask(passenger, (replyTo: ActorRef[PickupAnswer]) =>
                        ConfirmDriverAtPickup(rideId, driverId, replyTo)
                    ){
                        case Success(PassengerProtocol.PickupConfirmed(id)) => PickupConfirmationReceived(id, true , None )
                        case Sucess(PassengerProtocol.PickupRejected(id)) => PickupConfirmationReceived(id, false , None)    
                        case Falure(_) => PickupConfirmationReceived(id, false , Some("passenger didn't response"))

                    } 
            
            case PickupConfirmationReceived(id, true, _) =>
                if id == ride.id then 
                    context.log.info(s"passenger confirmed starting ride : ${id}")

                    driver ! StartRide(ride)
                    InProgress(context, ride, passenger, driver)



            case PickupConfirmationReceived(id, false , reason) =>
                if id == ride.id then
                    context.log.warm(s"Pickup rejected ride id: ${id} ")
                    Behaviors.stopped

            case RideFinished(id) =>
                if id == ride.id then
                    context.log.info(s"ride  : ${id} finished ! ")
                    dispatcher ! RideComplited(ride)


            case _ => 
                Behaviors.same

            
        }

   