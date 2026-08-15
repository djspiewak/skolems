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

import scala.annotation.unchecked.uncheckedVariance

private[skolems] sealed trait Parent2 {
  private[skolems] type Apply[_[_, _]]
}

trait Forall2[+F[_[_, _]]] extends Parent2 { outer =>
  private[skolems] type Apply[P[_, _]] = F[P] @uncheckedVariance
  def apply[P[_, _]]: F[P]
}

object Forall2 {
  // cannot be referenced outside of Forall2
  private[Forall2] type τ[_, _]

  def apply[F[_[_, _]]](ft: F[τ]): Forall2[F] =
    new Forall2[F] {
      def apply[P[_, _]]: F[P] = ft.asInstanceOf[F[P]]
    }

  /**
   * This is the implicit version of apply, but restructured and encoded
   * such that the F is unconstrained in in arity or fixity.
   */
  implicit def materialize[T <: Parent2](implicit ft: T#Apply[τ]): T =
    apply(ft).asInstanceOf[T]

  def raise[F[_[_, _]], B](f: Forall2[λ[P[_, _] => F[P] => B]]): ∃∃[F] => B =
    ef => f[ef.P](ef.value)

  def lower[F[_[_, _]], B](f: ∃∃[F] => B): Forall2[λ[P[_, _] => F[P] => B]] =
    Forall2[λ[P[_, _] => F[P] => B]](fp => f(∃∃[F](fp)))

  def lowerA[F[_[_, _]], B]: PartiallyAppliedLowerA[F, B] =
    new PartiallyAppliedLowerA[F, B]

  final class PartiallyAppliedLowerA[F[_[_, _]], B] {
    def apply[P[_, _]](f: ∃∃[F] => B): F[P] => B =
      lower[F, B](f)[P]
  }

  /**
   * Utilities to implicitly materialize let-bound polymorphic contexts.
   */
  /*object Implicits {
    implicit def materializeUnification[P <: Parent2, A, E](
        implicit P: P,
        ev: P#Apply[E] <:< A): A =
      ev(P.asInstanceOf[Forall2[P.Apply]][E])
  }*/
}
