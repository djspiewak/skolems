/*
 * Copyright 2019 Daniel Spiewak
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package skolems

trait Exists2[+F[_[_, _]]] extends Serializable {
  type P[_, _]
  val value: F[P]
}

object Exists2 {

  /**
   * A forgetful constructor which packs a concrete value into an existential.
   * This is mostly useful for explicitly assisting the compiler in sorting all
   * of this out.
   */
  def apply[F[_[_, _]]]: PartiallyApplied[F] =
    new PartiallyApplied[F]

  final class PartiallyApplied[F[_[_, _]]] {
    def apply[P0[_, _]](fp: F[P0]): Exists2[F] =
      new Exists2[F] {
        type P[A, B] = P0[A, B]
        val value = fp
      }
  }

  def unapply[F[_[_, _]]](ef: Exists2[F]): Some[F[P] forSome { type P[_, _] }] =
    Some(ef.value)

  /**
   * Tricksy overload for when you want everything to "just work(tm)".
   * The implicit modifiers are to allow the compiler to materialize
   * things through implicit search when relevant; don't be afraid to
   * call this function explicitly.
   */
  implicit def apply[F[_[_, _]], P0[_, _]](implicit fp: F[P0]): Exists2[F] =
    apply[F](fp)

  // non-implicit parameter version designed to provide nicer syntax
  implicit def coerce[F[_[_, _]], P0[_, _]](fp: F[P0]): Exists2[F] = apply(fp)

  def raise[F[_[_, _]], B](f: Exists2[λ[P[_, _] => F[P] => B]]): ∀∀[F] => B =
    af => f.value(af[f.P])

  // This cast is required because Scala's type inference will not allow
  // the parameter from the ∀ invocation (which is unreferenceable) to
  // flow "outward" and form the constrained input type of the function.
  // So because we don't have non-local inference in Scala, we need to
  // play tricks with erasure and cast from F[Any2].
  private type Any2[A, B] = Any

  def lower[F[_[_, _]], B](f: ∀∀[F] => B): Exists2[λ[P[_, _] => F[P] => B]] =
    Exists2[λ[P[_, _] => F[P] => B]]((fp: F[Any2]) => f(∀∀[F](fp.asInstanceOf)))

  def lowerE[F[_[_, _]], B](f: ∀∀[F] => B): (F[P] => B) forSome { type P[_, _] } =
    lower[F, B](f).value

  /**
   * Utilities to implicitly materialize native `forSome` contexts.
   */
  /*object Implicits {
    implicit def materialize[F[_]](implicit F: Exists[F]): F[A] forSome { type A } = F()
  }*/
}
