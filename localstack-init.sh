#!/bin/bash
awslocal sns create-topic --name topic-LOCAL
awslocal sqs create-queue --queue-name sqs-alfa-LOCAL-queue
awslocal sqs create-queue --queue-name sqs-beta-LOCAL-queue
awslocal sns subscribe --topic-arn arn:aws:sns:us-east-1:000000000000:topic-LOCAL --protocol sqs --notification-endpoint arn:aws:sqs:us-east-1:000000000000:sqs-alfa-LOCAL-queue
awslocal sns subscribe --topic-arn arn:aws:sns:us-east-1:000000000000:topic-LOCAL --protocol sqs --notification-endpoint arn:aws:sqs:us-east-1:000000000000:sqs-beta-LOCAL-queue
echo "LocalStack init complete"
