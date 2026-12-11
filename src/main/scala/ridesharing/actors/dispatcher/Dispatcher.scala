import akka.actor.typed.ActorRef
import akka.actor.typed.ActorSystem
import akka.actor.typed.Behavior
import akka.actor.typed.scaladsl.Behaviors
import akka.actor.typed.scaladsl.AbstractBehavior
import akka.actor.typed.scaladsl.ActorContext


trait DispatcherProtocol 

case class RideRequest(passenger: Passenger, pickup : Location, dropOff : Location, actor : ActorRef[PassengerProtocol]) extends DispatcherProtocol
case class RideStarted(ride : Ride) extends DispatcherProtocol
case class RideComplited(ride : Ride) extends DispatcherProtocol





object Dispatcher :
    def apply(pricingService: ActorRef[PricingRequest], blackListActor : ActorRef[BlackListRequest], driverManager : DriverManager) : Behavior[DispatcherProtocol] = Behaviors.setup{context => new Dispatcher(context,pricingService, blackListActor, driverManager)}



class Dispatcher(context : ActorContext[DispatcherProtocol],pricingService : ActorRef[PricingRequest], blackListActor : ActorRef[BlackListRequest], driverManager : DriverManager) extends AbstractBehavior[DispatcherProtocol](context) : 
    override def onMessage(message : DispatcherProtocol ) : Behavior[DispatcherProtocol] =
        message match 
            case RideRequest(passenger, pickup, dropOff, replyTo) =>
                context.log.info(s"recieve request from passenger : ${passenger.id}, name : ${passenger.name}")
                context.spawnAnonymous(DispatcherAggregator(passenger,pickup, dropOff,replyTo,blackListActor,pricingService,driverManager))
                Behaviors.same    
            
            case RideStarted(ride: Ride) =>
                driverManager.updateDriverAvailability(ride.driver.id, Availability.OnRide)
                Behaviors.same

            case RideComplited(ride : Ride) =>
                driverManager.updateDriverLocation(ride.driver.id, ride.dropOff)
                driverManager.updateDriverAvailability(ride.driver.id, Availability.Available)
                Behaviors.same                

            



    