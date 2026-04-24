package edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.unlockedStop;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Embeddable
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CompletedStopId implements Serializable {
  @Column(name = "username")
  private String username;

  @Column(name = "stop_id")
  private String stopId;
}
