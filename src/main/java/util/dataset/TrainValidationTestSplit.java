package util.dataset;

public record TrainValidationTestSplit<Data extends DataSet<?, ?>>(
        Data trainingSet,
        Data validationSet,
        Data testSet
) {}
