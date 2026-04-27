package edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.unlockedStop;

import edu.ntnu.idi.idatt.idatt2106_2026_09.validation.ValidationConstants;
import jakarta.persistence.*;
        import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
        import java.util.UUID;

/**
 * JPA entity representing the state of a stop point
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
  private CompletedStopId id;

  @NotBlank
  @Setter
  @MapsId("stopId")
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "stop_id", updatable = false)
  private StopPointStripped stop;
}