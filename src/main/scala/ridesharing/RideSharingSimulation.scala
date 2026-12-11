import akka.actor.typed.{ActorRef, ActorSystem, Behavior}
import akka.actor.typed.scaladsl.Behaviors
import scala.concurrent.duration.*



object RideSharingSimulation:

  sealed trait Command
  final case class PassengerFinished(label: String) extends Command
  private case object SimulationTimeout extends Command

  def apply(): Behavior[Command] =
    Behaviors.setup { context =>
      Behaviors.withTimers { timers =>

        println("Starting ride-sharing simulation...")

        
        val quadDrivers = QuadDrivers(QuadBounds(Location(0, 0), Location(10000, 10000)))
        val driverManager = new DriverManager(quadDrivers)

       
        val driverConfigurations: Vector[(Driver, Boolean)] = Vector(
          (Driver("John", 1, Location(21, 31)), false),
          (Driver("Alice", 2, Location(112, 433)), true),
          (Driver("Marc", 3, Location(250, 190)), false),
          (Driver("Sarah", 4, Location(800, 900)), true),
          (Driver("David", 5, Location(1300, 700)), true),
          (Driver("Emma", 6, Location(2400, 1600)), false),
          (Driver("Noah", 7, Location(4800, 3200)), true),
          (Driver("Lina", 8, Location(7500, 8200)), false),
          (Driver("Lucas", 9, Location(9200, 1500)), true),
          (Driver("Nora", 10, Location(6100, 9100)), true)
        )

        driverConfigurations.foreach { case (driver, acceptsOffers) =>
          val driverActor = context.spawn(
            DriverActor(driver, _ => acceptsOffers),
            s"driver-${driver.id}"
          )
          driverManager.addDriver(RegisteredDriver(driver, driverActor))
          println(
            s"Registered driver ${driver.name} at ${driver.location}; " +
              s"accepts offers: $acceptsOffers"
          )
        }

        
        val passengerBlackListActor = context.spawn(PassengerBlackListActor(), "blackListActor")
        val pricingService = context.spawn(
          PricingService(),
          "pricingService"
        )

        
        val dispatcher = context.spawn( Dispatcher(pricingService, passengerBlackListActor, driverManager), "dispatcher")

       
        val passengerScenarios = Vector(
          (
            "Passenger-1",
            new Passenger("Passenger-1", 1),Location(10, 20), Location(600, 800)),
          (
            "Passenger-2",
            new Passenger("Passenger-2", 2), Location(100, 400), Location(900, 1200)
          ),
          (
            "Passenger-3",
            new Passenger("Passenger-3", 3), Location(780, 850), Location(1500, 1100)
          ),
          (
            "Passenger-4",
            new Passenger("Passenger-4", 4), Location(1400, 800),Location(2200, 1000)
          ),
          (
            "Passenger-5",
            new Passenger("Passenger-5", 5), Location(2300, 1500), Location(3000, 2100)
          ),
          (
            "Passenger-6",
            new Passenger("Passenger-6", 6), Location(4700, 3000), Location(5200, 3600)
          ),
          (
            "Passenger-7",
            new Passenger("Passenger-7", 7), Location(7400, 8100), Location(8000, 8600)
          ),
          (
            "Passenger-8",
            new Passenger("Passenger-8", 8), Location(9000, 1400), Location(8500, 1100)
          ),
          (
            "Passenger-9",
            new Passenger("Passenger-9", 9), Location(5900, 9000), Location(6800, 9500)
          ),
          (
            "Passenger-10",
            new Passenger("Passenger-10", 10),
            Location(300, 200),
            Location(1200, 500)
          )
        )

        val passengerLabels = passengerScenarios.map(_._1).toSet

        // Each passenger actor sends its request as soon as it starts.
        // Spawning them in this loop means the requests are concurrent: do not
        // expect the responses to arrive in the same order as this vector.
        passengerScenarios.foreach { case (label, passenger, pickup, dropOff) =>
          context.spawn(
            SimulationPassengerActor(
              label,
              passenger,
              pickup,
              dropOff,
              dispatcher,
              context.self
            ),
            label.toLowerCase
          )
        }

        println(s"Launched ${passengerScenarios.size} passenger requests.")

        // Safety stop in case a request never receives a response. Normally,
        // the simulation stops as soon as every passenger has received a result.
        timers.startSingleTimer(SimulationTimeout, 30.seconds)

        def waitForPassengers(pending: Set[String]): Behavior[Command] =
          Behaviors.receiveMessage {
            case PassengerFinished(label) =>
              val updatedPending = pending - label
              println(
                s"Simulation received completion from $label " +
                  s"(${passengerLabels.size - updatedPending.size}/${passengerLabels.size})."
              )

              if updatedPending.isEmpty then
                println("All passenger requests have received a response. Simulation finished.")
                Behaviors.stopped
              else
                waitForPassengers(updatedPending)

            case SimulationTimeout =>
              println(
                "Simulation timed out. No response was received from: " +
                  pending.toList.sorted.mkString(", ")
              )
              Behaviors.stopped
          }

        waitForPassengers(passengerLabels)
      }
    }


/**
 * A passenger actor used only by this simulation.
 *
 * Your existing PassengerActor constructor takes only (passenger, dispatcher),
 * so the code shown in your Main does not let this file choose a different
 * pickup/drop-off for each passenger. This actor sends the same RideRequest
 * directly, with an individual pair of locations, and reports when it gets a
 * reply. The dispatcher and the rest of the application are unchanged.
 */
object SimulationPassengerActor:

  def apply(
      label: String,
      passenger: Passenger,
      pickup: Location,
      dropOff: Location,
      dispatcher: ActorRef[DispatcherProtocol],
      simulation: ActorRef[RideSharingSimulation.Command]
  ): Behavior[PassengerProtocol] =
    Behaviors.setup { context =>
      println(s"[$label] sending request: pickup=$pickup, drop-off=$dropOff")
      dispatcher ! RideRequest(passenger, pickup, dropOff, context.self)

      Behaviors.receiveMessage {
        case RideAssigned(driver, fare) =>
          println(s"[$label] assigned to driver ${driver.name}; fare=$fare")
          simulation ! RideSharingSimulation.PassengerFinished(label)
          Behaviors.stopped

        case RideRequestRejected(reason) =>
          println(s"[$label] request rejected: $reason")
          simulation ! RideSharingSimulation.PassengerFinished(label)
          Behaviors.stopped
      }
    }


@main
def runRideSharingSimulation(): Unit =
  ActorSystem(RideSharingSimulation(), "RideSharingSimulation")