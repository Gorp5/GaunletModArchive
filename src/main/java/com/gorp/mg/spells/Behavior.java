package com.gorp.mg.spells;

public enum Behavior {

    // In air behaviors
    SENTRY          {public String toString() { return "SENTRY"; }},
    FLOAT           {public String toString() { return "FLOAT"; }},
    TARGET          {public String toString() { return "TARGET"; }},
    MULTIPLY        {public String toString() { return "MULTIPLY"; }},
    RAY_CAST        {public String toString() { return "RAY_CAST"; }},
    IN_FLIGHT       {public String toString() { return "IN_FLIGHT"; }},
    TIMED           {public String toString() { return "TIMED"; }},
    ROLLS           {public String toString() { return "ROLLS"; }},


    // On hit behaviors
    EXPLODE         {public String toString() { return "EXPLODE"; }},

    // No Special Behaviors
    NONE            {public String toString() { return "NONE"; }};
}
