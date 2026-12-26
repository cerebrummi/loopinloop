default(parisizemax, 2000000000);
default(threadsizemax, 512000000);
{
  p = 10^2000 - 2295191;
  q = p + 2;
  cp = primecert(p);
  cq = primecert(q);
  if (!primecertisvalid(cp) || !primecertisvalid(cq), error("Invalid certificate"));
  write("Maximum-left-2295191.cert", cp);
  write("Maximum-right-2295191.cert", cq);
  print("Both certificates valid for left distance 2295191");
}
