package io.scalaland.chimney

import io.scalaland.chimney.dsl.*
import io.scalaland.chimney.scala213 as s213
import io.scalaland.chimney.scala3 as s3
import scala.util.chaining.*

class MacroCrossCompilationScala3Spec extends ChimneySpec {

  group("Scala 2.13 compiler analyzing Scala 3 code and Scala 3 compiler analyzing Scala 2.13 code") {

    test("should handle reading from and writing to sealed trait/enum") {
      // TODO: Only Scala 3 makes distinction between vals in pattern matching :/ Maybe we can fix this one day?
      (s3.Enums.Foo.A: s3.Enums.Foo).transformInto[s213.Sealed.Foo] ==> s213.Sealed.Foo.A
      (s3.Enums.Foo.B: s3.Enums.Foo).transformInto[s213.Sealed.Foo] ==> s213.Sealed.Foo.B
    }

    test("should use declaration order (not alphabetical) for position-based tuple transformations") {
      // SameTypeFields(third: Boolean, first: Boolean, second: Boolean)
      // Declaration order: third, first, second
      // Alphabetical order: first, second, third
      // With the cross-compilation bug, SameTypeFields(true, false, true) would give (false, true, true) instead of (true, false, true).
      s3.PositionOrdering.SameTypeFields(true, false, true).transformInto[(Boolean, Boolean, Boolean)] ==>
        (true, false, true)
      (true, false, true).transformInto[s3.PositionOrdering.SameTypeFields] ==>
        s3.PositionOrdering.SameTypeFields(true, false, true)

      // MixedFields(id: String, active: Boolean) — declaration order: id, active
      // Alphabetical order: active, id — would cause a compile error or wrong values.
      s3.PositionOrdering.MixedFields("hello", true).transformInto[(String, Boolean)] ==>
        ("hello", true)
      ("hello", true).transformInto[s3.PositionOrdering.MixedFields] ==>
        s3.PositionOrdering.MixedFields("hello", true)
    }
  }
}
