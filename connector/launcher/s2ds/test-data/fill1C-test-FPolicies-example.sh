export SIZE=${1:-2}
export MY_CONNECTOR=${2:-http://localhost:19193} #default SAT
export INIT_FOLDER=${3:-ContractOne}

me=$(basename "$0")
echo "Running $me with connector=$MY_CONNECTOR, init_dir=$INIT_FOLDER"


##--------------------Usage ------------------------##
# $1 = connector adress
#   ./init-test-FPolicies-example.sh
#   ./init-test-FPolicies-example.sh http://localhost:19193 base
#   ./init-test-FPolicies-example.sh http://localhost:19193 ""
#   ./init-test-FPolicies-example.sh "" base

##--------------------Run ------------------------##



for i in $(seq 1 $SIZE)
do

  export i=$i
  echo $(envsubst <  Assets/FPolicies-Examples/Init/$INIT_FOLDER/create-asset.json) | jq
  curl --data-raw ''"$(envsubst <  Assets/FPolicies-Examples/Init/$INIT_FOLDER/create-asset.json)"''\
    -H 'content-type: application/json' $MY_CONNECTOR/management/v3/assets \
    | jq

done

#--POST create policy
curl --data-raw ''"$(envsubst <  Assets/FPolicies-Examples/Init/$INIT_FOLDER/create-policy.json)"''  \
    -H 'content-type: application/json' $MY_CONNECTOR/management/v3/policydefinitions \
    | jq

#--POST create contract
curl --data-raw ''"$(envsubst <  Assets/FPolicies-Examples/Init/$INIT_FOLDER/create-contract-definition.json)"''   \
    -H 'content-type: application/json' $MY_CONNECTOR/management/v3/contractdefinitions \
  | jq