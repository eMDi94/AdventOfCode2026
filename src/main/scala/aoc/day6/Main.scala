package aoc.day6

import scala.util.Using
import scala.io.Source
import scala.util.Try
import scala.util.Success
import scala.util.Failure
import scala.annotation.tailrec

@main def part1(): Unit =
  parseFile("day6/input.txt") match
    case Failure(exception) =>
      println(exception.getMessage())
    case Success(system) =>
      val center = system.center
      println(s"The result of part 1 is $center")

class LightningSystem(connections: Map[Node, Set[Node]]):
  lazy val nodes: Set[Node] = connections.keySet

  lazy val center: Node =
    val edges =
      nodes.filter(node => connections.getOrElse(node, Set.empty).size <= 3)

    @tailrec
    def peel(frontier: Set[Node], seen: Set[Node]): Node =
      val next = frontier.flatMap(connections) -- seen
      if (next.isEmpty) then frontier.head
      else peel(next, seen ++ next)

    peel(edges, edges)

type Node = Int

def parseFile(file: String): Try[LightningSystem] =
  Using.resource(Source.fromResource(file)): source =>
    val lineIterator = source.getLines()

    def loop(
        currentConnections: Map[Node, Set[Node]]
    ): Try[Map[Node, Set[Node]]] =
      if (!lineIterator.hasNext) then Success(currentConnections)
      else
        val line = lineIterator.next()
        parseLine(line).flatMap: value =>
          val (node, connections) = value
          val newConnections = (Set((node, connections)) ++ connections.zip(
            Seq.fill(connections.size)(Set(node))
          )).foldLeft(currentConnections): (acc, item) =>
            val (node, connections) = item
            val current =
              acc.getOrElse(node, Set.empty) ++ connections
            acc + (node -> current)
          loop(newConnections)

    loop(Map.empty).map(LightningSystem(_))

def parseLine(line: String): Try[(Node, Set[Node])] =
  line match
    case s"$num-$list" =>
      for
        numInt <- Try(num.toInt)
        values = list.split(",")
        convertedValues <- values.toSet.map(num => Try(num.toInt)).sequence
      yield (numInt, convertedValues)
    case _ => Failure(new Throwable(s"Cannot parse $line"))

extension [T](seq: Set[Try[T]])
  def sequence: Try[Set[T]] =
    seq.foldRight(Try(Set.empty)): (item, acc) =>
      for
        a <- item
        as <- acc
      yield Set(a) ++ as
