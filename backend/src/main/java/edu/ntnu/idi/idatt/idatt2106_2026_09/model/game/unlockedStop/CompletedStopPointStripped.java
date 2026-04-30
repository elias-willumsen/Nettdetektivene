package edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.unlockedStop;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

/**
 * JPA entity representing the state of a stop point.
 * This combines CompletedStop in order to obtain which stops are unlocked
 * for a given user.
 */
@Entity
@Table(
        name = "completed_stops"
)
@Getter
@Setter
@NoArgsConstructor
@Builder
@AllArgsConstructor
@EqualsAndHashCode
public class CompletedStopPointStripped {

  @EmbeddedId
  private CompletedStop id;

  @NotBlank
  @Setter
  @MapsId("stopId")
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "stop_id", updatable = false)
  private StopPointStripped stop;
}