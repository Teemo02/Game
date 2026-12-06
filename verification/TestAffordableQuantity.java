package com.example.myconvenience;
public class TestAffordableQuantity {
 public static void main(String[] args) {
  long[] q={0,0,0}, c={900,450,750};
  q[0]=Desktop.affordableQuantity(100000,q,c,0,1000);
  if(q[0]!=111)throw new AssertionError(q[0]);
  q[1]=Desktop.affordableQuantity(100000,q,c,1,1000);
  if(q[1]!=0)throw new AssertionError(q[1]);
  q[0]=Desktop.affordableQuantity(100000,q,c,0,50);
  q[1]=Desktop.affordableQuantity(100000,q,c,1,1000);
  if(q[1]!=122||q[0]*c[0]+q[1]*c[1]>100000)throw new AssertionError();
  if(Desktop.affordableQuantity(0,q,c,2,1000)!=0)throw new AssertionError();
  System.out.println("PASS");
 }
}
