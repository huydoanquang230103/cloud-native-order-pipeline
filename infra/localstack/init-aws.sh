#!/usr/bin/env bash
set -euo pipefail

echo "[LocalStack Init] Creating S3 bucket: order-attachments"
awslocal s3 mb s3://order-attachments || true

echo "[LocalStack Init] Creating Secrets Manager secret: order-pipeline/db-credentials"
awslocal secretsmanager create-secret \
  --name order-pipeline/db-credentials \
  --secret-string '{"username":"order_user","password":"order_pass"}' \
  || true

echo "[LocalStack Init] Creating IAM policy & role for order-service"
awslocal iam create-policy \
  --policy-name OrderAttachmentS3Policy \
  --policy-document '{
    "Version": "2012-10-17",
    "Statement": [
      {
        "Effect": "Allow",
        "Action": ["s3:PutObject", "s3:GetObject", "s3:ListBucket"],
        "Resource": [
          "arn:aws:s3:::order-attachments",
          "arn:aws:s3:::order-attachments/*"
        ]
      }
    ]
  }' || true

awslocal iam create-role \
  --role-name order-service-role \
  --assume-role-policy-document '{
    "Version": "2012-10-17",
    "Statement": [
      {
        "Effect": "Allow",
        "Principal": {"Service": "ec2.amazonaws.com"},
        "Action": "sts:AssumeRole"
      }
    ]
  }' || true

awslocal iam attach-role-policy \
  --role-name order-service-role \
  --policy-arn arn:aws:iam::000000000000:policy/OrderAttachmentS3Policy || true

echo "[LocalStack Init] Done."
