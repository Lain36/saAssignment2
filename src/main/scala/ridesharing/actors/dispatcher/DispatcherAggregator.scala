
import akka.actor.typed.ActorRef
import akka.actor.typed.Behavior
import akka.actor.typed.scaladsl.Behaviors
import akka.actor.typed.scaladsl.ActorContext



trait Command

case class BlacklistAnswered(response : BlacklistResponse) extends Command

case class PricingAnswered(response: PricingResponse) extends Command

case class DriverAnswered(response: DriverOfferResponse) extends Command


sealed trait RideRequestReturn

case class RideAssigned(driver: Driver, fare: Float ) extends RideRequestReturn

case class RideRequestRejected(reason: String) extends RideRequestReturn



object DispatcherAggregator:

  // --------------------------------------------------
  // Actor creation
  // --------------------------------------------------

  def apply(passenger: Passenger, pickup: Location, dropOff: Location, replyTo: ActorRef[RideRequestReturn], blackListActor: ActorRef[BlackListRequest],
      pricingService: ActorRef[PricingRequest], driverManager: DriverManager): Behavior[Command] =Behaviors.setup { context =>
      // Create adapters for the service responses.
      val blacklistAdapter = context.messageAdapter[BlacklistResponse](BlacklistAnswered.apply )
      val pricingAdapter =context.messageAdapter[PricingResponse](PricingAnswered.apply)

      // Request both independent services.
      blackListActor ! CheckPassenger(passenger.id,blacklistAdapter)
      pricingService ! CalculateFare(pickup,dropOff,pricingAdapter)

      waitingForServices(context,passenger, pickup, dropOff,replyTo,driverManager,None,None)
    }


  // --------------------------------------------------
  // Phase 1: Wait for blacklist and pricing responses
  // --------------------------------------------------

  private def waitingForServices(context: ActorContext[Command], passenger: Passenger, pickup: Location, dropOff: Location, replyTo: ActorRef[RideRequestReturn],
      driverManager: DriverManager, blacklistResult: Option[Boolean], fareResult: Option[Float]): Behavior[Command] = Behaviors.receiveMessage {

      
      case BlacklistAnswered(CheckResult(id, true)) =>

        // Passenger is blacklisted: reject immediately.
        replyTo ! RideRequestRejected("Passenger is blacklisted")
        Behaviors.stopped


      case BlacklistAnswered(CheckResult(id, false)) =>

        // Eligibility confirmed.
        fareResult match

          case Some(fare) => 
            offerNextDriver(context, passenger, pickup, dropOff, fare, replyTo, driverManager, Set.empty)

          case None => 
            waitingForServices( context, passenger, pickup, dropOff, replyTo, driverManager, Some(false), None)


      case PricingAnswered(FareCalculated(fare)) =>

        // Fare is available.
        blacklistResult match

          case Some(false) =>
            offerNextDriver(context, passenger, pickup, dropOff, fare, replyTo, driverManager, Set.empty)
          case _ =>
            waitingForServices(context, passenger, pickup, dropOff, replyTo,driverManager, blacklistResult,Some(fare))

      case PricingAnswered(FareCalculationFailed(reason)) =>
        replyTo ! RideRequestRejected(s"Fare calculation failed: $reason")
        Behaviors.stopped
    }


  // --------------------------------------------------
  // Phase 2: Find and offer the ride to the next driver
  // --------------------------------------------------

  private def offerNextDriver(context: ActorContext[Command], passenger: Passenger, pickup: Location, dropOff: Location, fare: Float, 
  replyTo: ActorRef[RideRequestReturn], driverManager: DriverManager,rejectedDrivers: Set[Int]): Behavior[Command] =
    context.log.info(s"offerNextDriver call ; with passenger id : ${passenger.id}")
    driverManager.reserveClosestDriver( pickup,rejectedDrivers) match
      case None =>

        replyTo ! RideRequestRejected("No available driver")
        Behaviors.stopped


      case Some(registeredDriver) =>

        val driverAdapter = context.messageAdapter[DriverOfferResponse]( DriverAnswered.apply)

        registeredDriver.actorRef ! RideOffer(passenger, pickup, dropOff,driverAdapter)
        waitingForDriver( context, passenger, pickup, dropOff, fare, replyTo, driverManager, registeredDriver, rejectedDrivers)


  // --------------------------------------------------
  // Phase 3: Wait for the driver's decision
  // --------------------------------------------------

  private def waitingForDriver(context: ActorContext[Command],passenger: Passenger,pickup: Location,dropOff: Location, fare: Float,replyTo: ActorRef[RideRequestReturn],driverManager: DriverManager,currentDriver: RegisteredDriver,rejectedDrivers: Set[Int]
  ): Behavior[Command] =

    Behaviors.receiveMessage {

      // Driver accepts the offer.
      case DriverAnswered(OfferAccepted(driverId))
          if driverId == currentDriver.driver.id =>

        driverManager.updateDriverAvailability(driverId, Availability.OnRide)
        val activeDriver = currentDriver.driver.copy( availability = Availability.OnRide)
        replyTo ! RideAssigned(activeDriver, fare)
        Behaviors.stopped


      // Driver rejects the offer.
      case DriverAnswered(OfferRejected(driverId))
          if driverId == currentDriver.driver.id =>
        // Rejected driver becomes available again.
        driverManager.updateDriverAvailability(driverId, Availability.Available)
        // Try the next closest driver.
        offerNextDriver(context,passenger, pickup,dropOff, fare, replyTo, driverManager, rejectedDrivers + driverId)


      // Ignore an unexpected or late response.
      case DriverAnswered(other) =>

        context.log.warn(
          "Ignoring an unexpected driver response: {}",
          other
        )

        Behaviors.same
    }
