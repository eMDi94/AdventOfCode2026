package aoc.day3

import scala.util.Using
import scala.io.Source

@main def part1(): Unit =
  val forest = Forest.fromFile("day3/input.txt")
  val result = forest.squares
  println(s"The result of part 1 is $result")

case class Forest(data: Vector[Char], rows: Int, cols: Int):
  def apply(row: Int, col: Int): Char = data(row * cols + col)

  def squares: Int =
    ((0 until rows)
      .map: row =>
        val treeCols = (0 until cols).filter(this(row, _) == '#')
        treeCols
          .combinations(2)
          .count: items =>
            val (first, second) = (items.head, items.tail.head)
            val difference = second - first
            val nextRow = row + difference
            if nextRow < rows then
              val nextRowFirst = this(nextRow, first)
              val nextRowSecond = this(nextRow, second)
              nextRowFirst == '#' && nextRowSecond == '#'
            else false
      )
      .sum

object Forest:
  def fromFile(file: String): Forest =
    Using.resource(Source.fromResource(file)): source =>
      val lines = source.getLines().toVector
      val (rows, cols) = (lines.size, lines.head.size)
      val data = lines.flatMap(_.toVector)
      Forest(data, rows, cols)
