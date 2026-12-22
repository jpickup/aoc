package com.johnpickup.util;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.*;
import java.util.stream.Collectors;

public abstract class AStar<State> {

  protected abstract State initialState();
  protected abstract State targetState();

  protected abstract Collection<State> adjacentStates(State state);

  protected abstract long delta_g(State fromState, State toState);
  protected abstract long h(State state);

  public List<State> solve() {
    PriorityQueue<Node<State>> open = new PriorityQueue<>(Node::compareF);
    Map<State, Node<State>> openMap = new HashMap<>();
    Map<State, Node<State>> closedMap = new HashMap<>();

    Node<State> initialNode = node(initialState());
    initialNode.g = 0;
    initialNode.h = h(initialNode.state);
    initialNode.f = initialNode.h;
    open.add(initialNode);
    openMap.put(initialNode.state, initialNode);
    
    while (!open.isEmpty()) {
      Node<State> current = open.remove();
      openMap.remove(current.state);
      
      if (current.state.equals(targetState())) {
        return constructPath(current);
      }

      closedMap.put(current.state, current);

      Set<Node<State>> adjacent = adjacentStates(current.state).stream()
              .map(s -> node(s, current))
              .collect(Collectors.toSet());
      
      for (Node<State> neighbour : adjacent) {
          long tentativeG = current.g + delta_g(current.state, neighbour.state);
          
          // Check if already in open set
          Node<State> openNode = openMap.get(neighbour.state);
          if (openNode != null) {
            // If new path is better, update the existing node
            if (tentativeG < openNode.g) {
              open.remove(openNode);
              openNode.g = tentativeG;
              openNode.f = tentativeG + openNode.h;
              openNode.parent = current;
              open.add(openNode);
            }
            continue;
          }
          
          // Check if already in closed set
          Node<State> closedNode = closedMap.get(neighbour.state);
          if (closedNode != null) {
            // If new path is better, reopen the node
            if (tentativeG < closedNode.g) {
              closedMap.remove(neighbour.state);
              closedNode.g = tentativeG;
              closedNode.f = tentativeG + closedNode.h;
              closedNode.parent = current;
              open.add(closedNode);
              openMap.put(neighbour.state, closedNode);
            }
            continue;
          }
          
          // New state, add to open set
          neighbour.g = tentativeG;
          neighbour.h = h(neighbour.state);
          neighbour.f = neighbour.g + neighbour.h;
          open.add(neighbour);
          openMap.put(neighbour.state, neighbour);
      }
    }
    throw new RuntimeException("Failed to find solution");
  }

  private List<State> constructPath(Node<State> node) {
    List<State> result = new ArrayList<>();
    while (node != null) {
      result.addFirst(node.state);
      node = node.parent;
    }
    return result;
  }

  private Node<State> node(State state) {
    return new Node<>(state);
  }

  private Node<State> node(State state, Node<State> parent) {
    Node<State> node = new Node<>(state);
    node.parent = parent;
    return node;
  }

  @RequiredArgsConstructor
  @Getter
  @Setter
  @ToString
  static class Node<State> {
    final State state;
    Node<State> parent;
    long g = 0;
    long h = 0;
    long f = 0;

    public int compareF(Node<State> o) {
      return Long.compare(f, o.f);
    }

    public int compareG(Node<State> o) {
      return Long.compare(g, o.g);
    }

    @Override
    public boolean equals(Object o) {
      if (o == null || getClass() != o.getClass()) return false;
      Node<?> node = (Node<?>) o;
      return Objects.equals(state, node.state);
    }

    @Override
    public int hashCode() {
      return Objects.hashCode(state);
    }
  }
}

