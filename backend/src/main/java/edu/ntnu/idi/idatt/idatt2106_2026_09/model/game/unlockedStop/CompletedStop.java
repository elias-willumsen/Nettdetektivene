package edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.unlockedStop;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.UUID;

/**
 * Entity of the completed stops on a user.
 * Should be used in conjunction with StopPointStripped in order to get any
 * meaningful data.
 */
@Embeddable
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CompletedStop implements Serializable {
  /**
   * Username is stored as String.
   * Max length in DB is 31 characters.
   */
  @Column(name = "username")
  private String username;

  /**
   * stop_id is a UUID stored as 16 bytes in DB.
   */
  @Column(name = "stop_id", columnDefinition = "BINARY(16)")
  private UUID stopId;
}
