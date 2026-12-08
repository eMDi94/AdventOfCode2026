package aoc.day7

import scala.util.Using
import scala.io.Source
import scala.util.Try
import scala.util.Failure
import scala.util.Success

@main def part1(): Unit =
  parseFile("day7/input.txt") match
    case Failure(exception) =>
      println(exception.getMessage())
    case Success(instructionList) =>
      instructionList("SHOVEL") match
        case Some(point) =>
          println(s"The result of part 1 is (${point.x}, ${point.y})")
        case None => println("SHOVEL cannot be found")

case class InstructionList(locations: List[Location]):
  private val locationMap =
    locations.map(location => location.id -> location.instruction).toMap

  def apply(searchedId: Id): Option[Point2D] =
    locationMap
      .get(searchedId)
      .flatMap(evaluate)

  def evaluate(instruction: LocationInstruction): Option[Point2D] =
    instruction match
      case LocationInstruction.At(point)          => Some(point)
      case LocationInstruction.From(id, distance) =>
        locationMap
          .get(id)
          .flatMap(fromInstruction =>
            evaluate(fromInstruction).map(_ + distance)
          )
      case LocationInstruction.Between(id1, id2) =>
        for
          instruction1 <- locationMap.get(id1)
          instruction2 <- locationMap.get(id2)
          point1 <- evaluate(instruction1)
          point2 <- evaluate(instruction2)
        yield point1 *|* point2

case class Location(id: Id, instruction: LocationInstruction)

case class Point2D(x: Int, y: Int):
  def +(other: Point2D): Point2D = Point2D(x + other.x, y + other.y)
  def *|*(other: Point2D): Point2D =
    val midX = (x + other.x) / 2
    val midY = (y + other.y) / 2
    Point2D(midX, midY)

type Id = String

enum LocationInstruction:
  case At(val point: Point2D)
  case From(id: Id, distance: Point2D)
  case Between(id1: Id, id2: Id)

def parseFile(file: String): Try[InstructionList] =
  Using.resource(Source.fromResource(file)): source =>
    source.getLines().map(parseLine).toList.sequence.map(InstructionList(_))

def parseLine(line: String): Try[Location] =
  line match
    case s"$id is at ${I(x)},${I(y)}" =>
      Success(Location(id, LocationInstruction.At(Point2D(x, y))))
    case s"$id is between $p1 and $p2" =>
      Success(Location(id, LocationInstruction.Between(p1, p2)))
    case s"$id is ${I(x)},${I(y)} from $origin" =>
      Success(Location(id, LocationInstruction.From(origin, Point2D(x, y))))
    case _ =>
      Failure(new Throwable(s"Unparsable line $line"))

object I:
  def unapply(s: String): Option[Int] =
    s.toIntOption

extension [T](list: List[Try[T]])
  def sequence: Try[List[T]] =
    list.foldRight(Try(List.empty)): (item, acc) =>
      for
        a <- item
        as <- acc
      yield a :: as
