package io.scalaland.chimney.scala3

object PositionOrdering {
  // Fields with the same type and declaration order that does NOT match alphabetical order.
  // With the bug (sorting by unavailable Position → fallback to alphabetical "first","second","third"),
  // SameTypeFields(true, false, true) would transform to (false, true, true) instead of (true, false, true).
  final case class SameTypeFields(third: Boolean, first: Boolean, second: Boolean)

  // Fields with declaration order id, active — alphabetical would give active, id.
  // With the bug the macro would try to assign active:Boolean to _1:String → compile error.
  // With the fix it correctly gives (id, active) = ("hello", true).
  final case class MixedFields(id: String, active: Boolean)
}
