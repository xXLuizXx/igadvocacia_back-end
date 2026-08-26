FROM ubuntu:latest
LABEL authors="luiz-fernando"

ENTRYPOINT ["top", "-b"]